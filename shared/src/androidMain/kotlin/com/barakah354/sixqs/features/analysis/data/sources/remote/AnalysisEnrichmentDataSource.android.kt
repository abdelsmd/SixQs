package com.barakah354.sixqs.features.analysis.data.sources.remote

import com.barakah354.sixqs.features.analysis.data.models.EnrichedAnalysis
import com.barakah354.sixqs.features.analysis.data.models.EnrichedPerson
import com.barakah354.sixqs.features.analysis.data.models.EnrichedPlace
import com.barakah354.sixqs.features.analysis.data.models.EnrichedSocialLink
import com.barakah354.sixqs.features.analysis.data.models.RawAnalysisDto
import com.barakah354.sixqs.features.analysis.data.models.RawGlossaryTermDto
import com.barakah354.sixqs.features.analysis.data.models.RawPersonDto
import com.barakah354.sixqs.features.analysis.data.models.RawPlaceDto
import com.barakah354.sixqs.features.analysis.data.models.RawQuestionBaseDto
import com.barakah354.sixqs.features.analysis.data.models.RawWhenDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import org.koin.dsl.module
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.Instant
import java.time.OffsetDateTime
import kotlin.time.Duration.Companion.milliseconds

class AnalysisEnrichmentDataSourceImpl : AnalysisEnrichmentDataSource {

    private val nominatimMutex = Mutex()
    private var lastNominatimRequestAt = 0L

    override suspend fun enrich(
        analysisId: String,
        raw: RawAnalysisDto,
        lang: String,
        canonicalUrl: String,
        sourceName: String,
    ): EnrichedAnalysis = coroutineScope {
        val semaphore = Semaphore(CONCURRENCY)

        val peopleDeferred = (raw.who.people).map { person ->
            async {
                semaphore.withPermit {
                    enrichPerson(person, lang)
                }
            }
        }

        val placesDeferred = (raw.where.places).map { place ->
            async {
                semaphore.withPermit {
                    enrichPlace(place, lang)
                }
            }
        }

        val people = peopleDeferred.awaitAll()
        val places = placesDeferred.awaitAll()

        EnrichedAnalysis(
            id = analysisId,
            title = raw.title?.trim()?.takeIf { it.isNotEmpty() } ?: "Untitled article",
            oneLineSummary = raw.oneLineSummary?.trim().orEmpty(),
            articleLanguage = raw.articleLanguage?.trim()?.takeIf { it.isNotEmpty() } ?: lang,
            sourceName = sourceName,
            canonicalUrl = canonicalUrl,
            what = raw.what.cleaned(),
            whoBase = RawQuestionBaseDto(
                headline = raw.who.headline?.trim().orEmpty(),
                details = raw.who.details?.trim().orEmpty(),
                confidence = raw.who.confidence,
                notStatedNote = raw.who.notStatedNote?.trim()?.takeIf { it.isNotEmpty() },
            ),
            people = people,
            whenQuestion = RawWhenDto(
                headline = raw.whenQuestion.headline?.trim().orEmpty(),
                details = raw.whenQuestion.details?.trim().orEmpty(),
                confidence = raw.whenQuestion.confidence,
                notStatedNote = raw.whenQuestion.notStatedNote?.trim()?.takeIf { it.isNotEmpty() },
                eventDatetime = normalizeIsoDate(raw.whenQuestion.eventDatetime),
                endDatetime = normalizeIsoDate(raw.whenQuestion.endDatetime),
                timezone = raw.whenQuestion.timezone?.trim()?.takeIf { it.isNotEmpty() },
                precision = raw.whenQuestion.precision,
                originalText = raw.whenQuestion.originalText?.trim().orEmpty(),
            ),
            whereBase = RawQuestionBaseDto(
                headline = raw.where.headline?.trim().orEmpty(),
                details = raw.where.details?.trim().orEmpty(),
                confidence = raw.where.confidence,
                notStatedNote = raw.where.notStatedNote?.trim()?.takeIf { it.isNotEmpty() },
            ),
            places = places,
            whyBase = RawQuestionBaseDto(
                headline = raw.why.headline?.trim().orEmpty(),
                details = raw.why.details?.trim().orEmpty(),
                confidence = raw.why.confidence,
                notStatedNote = raw.why.notStatedNote?.trim()?.takeIf { it.isNotEmpty() },
            ),
            whyGlossary = cleanGlossary(raw.why.glossary),
            howBase = RawQuestionBaseDto(
                headline = raw.how.headline?.trim().orEmpty(),
                details = raw.how.details?.trim().orEmpty(),
                confidence = raw.how.confidence,
                notStatedNote = raw.how.notStatedNote?.trim()?.takeIf { it.isNotEmpty() },
            ),
            howGlossary = cleanGlossary(raw.how.glossary),
        )
    }

    private suspend fun enrichPerson(person: RawPersonDto, lang: String): EnrichedPerson {
        val base = EnrichedPerson(
            name = person.name.trim().ifEmpty { "Unknown" },
            entityType = if (person.entityKind == "organization") "organization" else "person",
            roleInStory = person.roleInStory.trim(),
            description = person.description.trim(),
            isPublicFigure = person.isPublicFigure,
            isObscure = person.isObscure,
        )

        val term = person.wikipediaSearchTerm?.trim()?.takeIf { it.isNotEmpty() } ?: return base
        val search = withTimeoutOrNull(LOOKUP_TIMEOUT_MS.milliseconds) { searchWikipedia(term, lang) } ?: return base
        val page = withTimeoutOrNull(LOOKUP_TIMEOUT_MS.milliseconds) {
            resolveWikiPage(search.first, search.second)
        } ?: return base

        val socials = if (base.isPublicFigure && page.wikidataId != null) {
            withTimeoutOrNull(LOOKUP_TIMEOUT_MS.milliseconds) { getSocialLinks(page.wikidataId) } ?: emptyList()
        } else {
            emptyList()
        }

        return base.copy(
            wikipediaUrl = page.url,
            imageUrl = page.imageUrl,
            social = socials,
        )
    }

    private suspend fun enrichPlace(place: RawPlaceDto, lang: String): EnrichedPlace {
        var wikiUrl: String? = null
        var lat: Double? = null
        var lng: Double? = null

        val term = place.wikipediaSearchTerm?.trim()?.takeIf { it.isNotEmpty() }
        if (term != null) {
            val search = withTimeoutOrNull(LOOKUP_TIMEOUT_MS.milliseconds) { searchWikipedia(term, lang) }
            if (search != null) {
                val page = withTimeoutOrNull(LOOKUP_TIMEOUT_MS.milliseconds) {
                    resolveWikiPage(search.first, search.second)
                }
                if (page != null) {
                    wikiUrl = page.url
                    if (page.lat != null && page.lng != null) {
                        lat = page.lat
                        lng = page.lng
                    }
                }
            }
        }

        if (lat == null) {
            val query = listOfNotNull(
                place.name.trim().takeIf { it.isNotEmpty() },
                place.contextHint.trim().takeIf { it.isNotEmpty() },
            ).joinToString(", ")

            if (query.isNotEmpty()) {
                val coords = withTimeoutOrNull(LOOKUP_TIMEOUT_MS.milliseconds) { geocodeNominatim(query) }
                if (coords != null) {
                    lat = coords.first
                    lng = coords.second
                }
            }
        }

        return EnrichedPlace(
            name = place.name.trim().ifEmpty { "Unknown" },
            contextHint = place.contextHint.trim(),
            wikipediaUrl = wikiUrl,
            lat = lat,
            lng = lng,
            isObscure = place.isObscure,
        )
    }

    // ----------------------------- Wikipedia & Wikidata

    private data class WikiLookup(
        val url: String?,
        val wikidataId: String?,
        val lat: Double?,
        val lng: Double?,
        val imageUrl: String? = null,
    )

    private suspend fun searchWikipedia(term: String, lang: String): Pair<String, String>? {
        val langs = if (lang == "en") listOf("en") else listOf(lang, "en")
        for (l in langs) {
            val encoded = withContext(Dispatchers.IO) {
                URLEncoder.encode(term, "UTF-8")
            }
            val url = "https://$l.wikipedia.org/w/api.php?action=query&list=search&format=json&utf8=1&srlimit=1&srsearch=$encoded"
            val body = fetchJsonString(url, WIKI_UA) ?: continue
            val hitTitle = runCatching {
                JSONObject(body)
                    .optJSONObject("query")
                    ?.optJSONArray("search")
                    ?.optJSONObject(0)
                    ?.optString("title")
                    ?.takeIf { it.isNotBlank() }
            }.getOrNull()
            if (hitTitle != null) return l to hitTitle
        }
        return null
    }

    private suspend fun resolveWikiPage(lang: String, title: String): WikiLookup? {
        val encoded = withContext(Dispatchers.IO) {
            URLEncoder.encode(title.replace(' ', '_'), "UTF-8")
        }
        val restUrl = "https://$lang.wikipedia.org/api/rest_v1/page/summary/$encoded"
        val body = fetchJsonString(restUrl, WIKI_UA) ?: return null
        val summary = runCatching { JSONObject(body) }.getOrNull() ?: return null

        val pageUrl = summary.optJSONObject("content_urls")
            ?.optJSONObject("desktop")
            ?.optString("page")
            ?.takeIf { it.isNotBlank() }
        val imageUrl = summary.optJSONObject("thumbnail")
            ?.optString("source")
            ?.takeIf { it.isNotBlank() }
        val wikidataId = summary.optString("wikibase_item").takeIf { it.isNotBlank() }
        val coords = summary.optJSONObject("coordinates")
        var lat = coords?.optDouble("lat")?.takeIf { !it.isNaN() }
        var lng = coords?.optDouble("lon")?.takeIf { !it.isNaN() }

        var finalUrl = pageUrl
        if (wikidataId != null && lang != "en") {
            val entityBody = fetchJsonString(
                "https://www.wikidata.org/wiki/Special:EntityData/$wikidataId.json",
                WIKI_UA
            )
            if (entityBody != null) {
                runCatching {
                    val item = JSONObject(entityBody)
                        .optJSONObject("entities")
                        ?.optJSONObject(wikidataId)
                    val sitelinks = item?.optJSONObject("sitelinks")
                    val sitelinkTitle = sitelinks?.optJSONObject("${lang}wiki")?.optString("title")
                        ?.takeIf { it.isNotBlank() }
                        ?: sitelinks?.optJSONObject("enwiki")?.optString("title")?.takeIf { it.isNotBlank() }
                    if (sitelinkTitle != null) {
                        val encSite = URLEncoder.encode(sitelinkTitle.replace(' ', '_'), "UTF-8")
                        finalUrl = "https://$lang.wikipedia.org/wiki/$encSite"
                    }
                    if (lat == null) {
                        val p625 = item?.optJSONObject("claims")
                            ?.optJSONArray("P625")
                            ?.optJSONObject(0)
                            ?.optJSONObject("mainsnak")
                            ?.optJSONObject("datavalue")
                            ?.optJSONObject("value")
                        val pLat = p625?.optDouble("latitude")?.takeIf { !it.isNaN() }
                        val pLng = p625?.optDouble("longitude")?.takeIf { !it.isNaN() }
                        if (pLat != null && pLng != null) {
                            lat = pLat
                            lng = pLng
                        }
                    }
                }
            }
        }

        if (finalUrl == null && wikidataId == null) return null
        return WikiLookup(url = finalUrl, wikidataId = wikidataId, lat = lat, lng = lng, imageUrl = imageUrl)
    }

    private suspend fun getSocialLinks(wikidataId: String): List<EnrichedSocialLink> {
        val body = fetchJsonString(
            "https://www.wikidata.org/wiki/Special:EntityData/$wikidataId.json",
            WIKI_UA
        ) ?: return emptyList()

        val claims = runCatching {
            JSONObject(body)
                .optJSONObject("entities")
                ?.optJSONObject(wikidataId)
                ?.optJSONObject("claims")
        }.getOrNull() ?: return emptyList()

        val links = mutableListOf<EnrichedSocialLink>()
        for ((prop, platform, urlBuilder) in SOCIAL_PROPS) {
            val value = claims.optJSONArray(prop)
                ?.optJSONObject(0)
                ?.optJSONObject("mainsnak")
                ?.optJSONObject("datavalue")
                ?.optString("value")
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
            if (value != null && links.none { it.platform == platform }) {
                links.add(EnrichedSocialLink(platform = platform, url = urlBuilder(value)))
            }
        }
        return links
    }

    // ----------------------------- Nominatim Geocoding Fallback

    private suspend fun geocodeNominatim(query: String): Pair<Double, Double>? {
        nominatimMutex.withLock {
            val elapsed = System.currentTimeMillis() - lastNominatimRequestAt
            if (elapsed < 1000L) delay((1000L - elapsed).milliseconds)
            lastNominatimRequestAt = System.currentTimeMillis()
        }

        val encoded = withContext(Dispatchers.IO) {
            URLEncoder.encode(query, "UTF-8")
        }
        val url = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=1&q=$encoded"
        val body = fetchJsonString(url, NOMINATIM_UA) ?: return null
        return runCatching {
            val hit = JSONArray(body).optJSONObject(0) ?: return null
            val lat = hit.optString("lat").toDoubleOrNull()
            val lng = hit.optString("lon").toDoubleOrNull()
            if (lat != null && lng != null && lat.isFinite() && lng.isFinite()) {
                lat to lng
            } else {
                null
            }
        }.getOrNull()
    }

    private suspend fun fetchJsonString(url: String, userAgent: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = WIKI_TIMEOUT_MS
                    readTimeout = WIKI_TIMEOUT_MS
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", userAgent)
                    setRequestProperty("Accept", "application/json")
                }
                try {
                    if (conn.responseCode in 200..299) {
                        conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    } else {
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }

    // ----------------------------- Helpers

    private fun RawQuestionBaseDto.cleaned(): RawQuestionBaseDto = copy(
        headline = headline?.trim().orEmpty(),
        details = details?.trim().orEmpty(),
        notStatedNote = notStatedNote?.trim()?.takeIf { it.isNotEmpty() },
    )

    private fun cleanGlossary(glossary: List<RawGlossaryTermDto>): List<RawGlossaryTermDto> {
        val seen = HashSet<String>()
        return glossary.mapNotNull { entry ->
            val term = entry.term.trim()
            val explanation = entry.simpleExplanation.trim()
            if (term.isEmpty() || explanation.isEmpty()) return@mapNotNull null
            val key = term.lowercase()
            if (!seen.add(key)) return@mapNotNull null
            RawGlossaryTermDto(term = term, simpleExplanation = explanation)
        }
    }

    private fun normalizeIsoDate(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return runCatching { Instant.parse(raw).toString() }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(raw).toInstant().toString() }.getOrNull()
    }

    private companion object {
        const val CONCURRENCY = 6
        const val LOOKUP_TIMEOUT_MS = 10_000L
        const val WIKI_TIMEOUT_MS = 8_000
        const val WIKI_UA = "SixQsBot/1.0 (https://sixqs.app; contact@sixqs.app) android-enricher"
        const val NOMINATIM_UA = "SixQsBot/1.0 (https://sixqs.app; contact@sixqs.app) android-geocoder"

        val SOCIAL_PROPS: List<Triple<String, String, (String) -> String>> = listOf(
            Triple("P2002", "x") { id -> "https://x.com/$id" },
            Triple("P2003", "instagram") { id -> "https://www.instagram.com/$id/" },
            Triple("P2013", "facebook") { id -> "https://www.facebook.com/$id/" },
            Triple("P2397", "youtube") { id -> "https://www.youtube.com/channel/$id" },
            Triple("P7085", "tiktok") { id -> "https://www.tiktok.com/@$id" },
            Triple("P6634", "linkedin") { id -> "https://www.linkedin.com/in/$id/" },
        )
    }
}

actual fun getAnalysisEnrichmentDataSource() = module {
    single<AnalysisEnrichmentDataSource> { AnalysisEnrichmentDataSourceImpl() }
}
