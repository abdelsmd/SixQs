package com.barakah354.sixqs.features.analysis.data.models

import com.barakah354.sixqs.features.analysis.data.enums.Confidence
import com.barakah354.sixqs.features.analysis.data.enums.Precision
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RawPersonDto(
    val name: String,
    @SerialName("entity_type") val entityType: String? = null,
    @SerialName("role_in_story") val roleInStory: String,
    val description: String,
    @SerialName("wikipedia_search_term") val wikipediaSearchTerm: String? = null,
    @SerialName("entity_kind") val entityKind: String,
    @SerialName("is_public_figure") val isPublicFigure: Boolean = false,
    @SerialName("is_obscure") val isObscure: Boolean = false,
)

@Serializable
data class RawPlaceDto(
    val name: String,
    @SerialName("context_hint") val contextHint: String,
    @SerialName("wikipedia_search_term") val wikipediaSearchTerm: String? = null,
    @SerialName("approx_lat") val approxLat: Double? = null,
    @SerialName("approx_lng") val approxLng: Double? = null,
    @SerialName("is_obscure") val isObscure: Boolean = false,
)

@Serializable
data class RawGlossaryTermDto(
    val term: String,
    @SerialName("simple_explanation") val simpleExplanation: String,
)

@Serializable
data class RawQuestionBaseDto(
    val headline: String? = null,
    val details: String? = null,
    val confidence: String,
    @SerialName("not_stated_note") val notStatedNote: String? = null,
)

@Serializable
data class RawWhoDto(
    val headline: String? = null,
    val details: String? = null,
    val confidence: String,
    @SerialName("not_stated_note") val notStatedNote: String? = null,
    val people: List<RawPersonDto> = emptyList(),
)

@Serializable
data class RawWhenDto(
    val headline: String? = null,
    val details: String? = null,
    val confidence: String,
    @SerialName("not_stated_note") val notStatedNote: String? = null,
    @SerialName("event_datetime") val eventDatetime: String? = null,
    @SerialName("end_datetime") val endDatetime: String? = null,
    val timezone: String? = null,
    val precision: String,
    @SerialName("original_text") val originalText: String? = null,
)

@Serializable
data class RawWhereDto(
    val headline: String? = null,
    val details: String? = null,
    val confidence: String,
    @SerialName("not_stated_note") val notStatedNote: String? = null,
    val places: List<RawPlaceDto> = emptyList(),
)

@Serializable
data class RawGlossaryQuestionDto(
    val headline: String? = null,
    val details: String? = null,
    val confidence: String,
    @SerialName("not_stated_note") val notStatedNote: String? = null,
    val glossary: List<RawGlossaryTermDto> = emptyList(),
)

@Serializable
data class RawAnalysisDto(
    val title: String? = null,
    @SerialName("one_line_summary") val oneLineSummary: String? = null,
    @SerialName("article_language") val articleLanguage: String? = null,
    val what: RawQuestionBaseDto,
    val who: RawWhoDto,
    @SerialName("when") val whenQuestion: RawWhenDto,
    val where: RawWhereDto,
    val why: RawGlossaryQuestionDto,
    val how: RawGlossaryQuestionDto,
) {
    fun isValid(): Boolean {
        if (title.isNullOrBlank()) return false
        if (oneLineSummary == null) return false
        if (articleLanguage.isNullOrBlank()) return false

        val validConfidences = Confidence.entries.map { it.value }.toSet()
        val validPrecisions = Precision.entries.map { it.value }.toSet()

        if (what.confidence !in validConfidences) return false
        if (who.confidence !in validConfidences) return false
        if (whenQuestion.confidence !in validConfidences || whenQuestion.precision !in validPrecisions) return false
        if (where.confidence !in validConfidences) return false
        if (why.confidence !in validConfidences) return false
        if (how.confidence !in validConfidences) return false

        if (who.people.any { it.name.isBlank() || (it.entityKind != "person" && it.entityKind != "organization") }) {
            return false
        }
        if (where.places.any { it.name.isBlank() }) {
            return false
        }
        return true
    }
}

@Serializable
data class EnrichedSocialLink(
    val platform: String,
    val url: String,
)

@Serializable
data class EnrichedPerson(
    val name: String,
    val entityType: String,
    val roleInStory: String,
    val description: String,
    val wikipediaUrl: String? = null,
    val imageUrl: String? = null,
    val social: List<EnrichedSocialLink> = emptyList(),
    val isPublicFigure: Boolean = false,
    val isObscure: Boolean = false,
)

@Serializable
data class EnrichedPlace(
    val name: String,
    val contextHint: String,
    val wikipediaUrl: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val isObscure: Boolean = false,
)

@Serializable
data class EnrichedAnalysis(
    val id: String,
    val title: String,
    val oneLineSummary: String,
    val articleLanguage: String,
    val sourceName: String,
    val canonicalUrl: String,
    val what: RawQuestionBaseDto,
    val whoBase: RawQuestionBaseDto,
    val people: List<EnrichedPerson>,
    val whenQuestion: RawWhenDto,
    val whereBase: RawQuestionBaseDto,
    val places: List<EnrichedPlace>,
    val whyBase: RawQuestionBaseDto,
    val whyGlossary: List<RawGlossaryTermDto>,
    val howBase: RawQuestionBaseDto,
    val howGlossary: List<RawGlossaryTermDto>,
)
