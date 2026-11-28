package com.barakah354.sixqs.features.analysis.data.sources.remote

import android.text.Html
import com.barakah354.sixqs.features.app.exceptions.BadRequestException
import com.barakah354.sixqs.features.app.exceptions.NetworkException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.koin.dsl.module
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.URI
import java.net.URL

class ArticleScraperDataSourceImpl : ArticleScraperDataSource {

    override suspend fun fetchAndExtract(url: String): ExtractedArticle = withContext(Dispatchers.IO) {
        val (html, finalUrl) = fetchHtml(url)
        extractArticle(html, finalUrl)
    }

    // ----------------------------- Fetcher + SSRF Guard

    private fun fetchHtml(rawUrl: String): Pair<String, String> {
        var current = rawUrl
        var redirectCount = 0

        while (true) {
            val parsed = runCatching { URL(current) }.getOrNull()
                ?: throw BadRequestException("Invalid URL")
            val protocol = parsed.protocol.lowercase()
            if (protocol != "http" && protocol != "https") {
                throw BadRequestException("Only http and https are supported")
            }

            assertHostIsPublic(parsed.host)

            val connection = (parsed.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty(
                    "Accept",
                    "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"
                )
                setRequestProperty("Accept-Language", "en-US,en;q=0.9")
            }

            try {
                val status = connection.responseCode
                if (status in 300..399) {
                    val location = connection.getHeaderField("Location")
                        ?: throw NetworkException("Redirect without a target")
                    if (redirectCount >= MAX_REDIRECTS) {
                        throw NetworkException("Too many redirects")
                    }
                    redirectCount++
                    current = URI(current).resolve(location).toString()
                    continue
                }

                if (status !in 200..299) {
                    throw NetworkException("The site responded with status $status")
                }

                val declaredLength = connection.contentLengthLong
                if (declaredLength > MAX_BODY_BYTES) {
                    throw BadRequestException("The article page is too large")
                }

                val buffer = ByteArrayOutputStream()
                val chunk = ByteArray(8192)
                var total = 0
                connection.inputStream.use { input ->
                    while (true) {
                        val read = input.read(chunk)
                        if (read == -1) break
                        total += read
                        if (total > MAX_BODY_BYTES) {
                            throw BadRequestException("The article page is too large")
                        }
                        buffer.write(chunk, 0, read)
                    }
                }

                val html = buffer.toString(Charsets.UTF_8.name())
                return html to current
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun assertHostIsPublic(host: String) {
        val lower = host.lowercase()
        if (lower.isEmpty() || lower == "localhost" || lower.endsWith(".localhost") || lower.endsWith(".local")) {
            throw BadRequestException("Host is not allowed")
        }
        val addresses = runCatching { InetAddress.getAllByName(host) }.getOrNull()
            ?: throw NetworkException("Could not resolve host")
        if (addresses.isEmpty() || addresses.any { !isPublicAddress(it) }) {
            throw BadRequestException("Host resolves to a restricted address")
        }
    }

    private fun isPublicAddress(addr: InetAddress): Boolean {
        if (addr.isAnyLocalAddress ||
            addr.isLoopbackAddress ||
            addr.isLinkLocalAddress ||
            addr.isSiteLocalAddress ||
            addr.isMulticastAddress
        ) {
            return false
        }
        return when (addr) {
            is Inet4Address -> {
                val b = addr.address
                val b0 = b[0].toInt() and 0xFF
                val b1 = b[1].toInt() and 0xFF
                when {
                    b0 == 0 -> false
                    b0 == 10 -> false
                    b0 == 100 && b1 in 64..127 -> false // CGNAT 100.64.0.0/10
                    b0 == 127 -> false
                    b0 == 169 && b1 == 254 -> false
                    b0 == 172 && b1 in 16..31 -> false
                    b0 == 192 && b1 == 168 -> false
                    b0 >= 224 -> false
                    else -> true
                }
            }
            is Inet6Address -> {
                val first = addr.address[0].toInt() and 0xFF
                // Unique local fc00::/7
                (first and 0xFE) != 0xFC
            }
            else -> false
        }
    }

    // ----------------------------- Extraction & Metadata

    private fun extractArticle(html: String, baseUrl: String): ExtractedArticle {
        val metaTitle = extractMetaContent(html, "property", "og:title")
            ?: extractTagText(html, "title")
        val siteName = extractMetaContent(html, "property", "og:site_name")
        val ogUrl = extractMetaContent(html, "property", "og:url")
        val canonicalHref = extractLinkRel(html, "canonical")
        val canonicalUrl = resolveUrl(canonicalHref ?: ogUrl, baseUrl)

        val publishedAt = extractJsonLdDatePublished(html)
            ?: extractMetaContent(html, "property", "article:published_time")
            ?: extractMetaContent(html, "name", "date")
            ?: extractMetaContent(html, "name", "pubdate")
            ?: extractAttr(html, "time", "datetime")

        val articleLang = extractAttr(html, "html", "lang")
            ?: extractMetaContent(html, "property", "og:locale")

        val text = extractReadableBody(html)
        if (text.length < MIN_TEXT_CHARS) {
            throw BadRequestException("Could not read this article (paywall or unsupported page)")
        }

        return ExtractedArticle(
            text = text.take(MAX_TEXT_CHARS),
            title = metaTitle?.trim()?.takeIf { it.isNotEmpty() },
            siteName = siteName?.trim()?.takeIf { it.isNotEmpty() },
            publishedAt = publishedAt?.trim()?.takeIf { it.isNotEmpty() },
            articleLang = articleLang?.trim()?.takeIf { it.isNotEmpty() },
            canonicalUrl = canonicalUrl,
            finalUrl = baseUrl,
        )
    }

    private fun extractReadableBody(html: String): String {
        val cleaned = html
            .replace(Regex("(?is)<(script|style|noscript|svg|nav|header|footer|aside)[^>]*>.*?</\\1>"), " ")
        val articleMatch = Regex("(?is)<article[^>]*>(.*?)</article>").find(cleaned)?.groupValues?.get(1)
            ?: Regex("(?is)<main[^>]*>(.*?)</main>").find(cleaned)?.groupValues?.get(1)
            ?: cleaned

        val paragraphs = Regex("(?is)<p[^>]*>(.*?)</p>")
            .findAll(articleMatch)
            .map { stripTags(it.groupValues[1]) }
            .filter { it.length >= 20 }
            .toList()

        val combined = if (paragraphs.isNotEmpty()) {
            paragraphs.joinToString(" ")
        } else {
            stripTags(articleMatch)
        }
        return combined.replace(Regex("\\s+"), " ").trim()
    }

    private fun stripTags(fragment: String): String {
        val noTags = fragment.replace(Regex("(?is)<[^>]+>"), " ")
        return Html.fromHtml(noTags, Html.FROM_HTML_MODE_LEGACY).toString()
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun extractJsonLdDatePublished(html: String): String? {
        val regex = Regex("(?is)<script[^>]*type=[\"']application/ld\\+json[\"'][^>]*>(.*?)</script>")
        for (match in regex.findAll(html)) {
            val raw = match.groupValues[1].trim()
            if (raw.isEmpty()) continue
            runCatching {
                val parsed = if (raw.startsWith("[")) JSONArray(raw) else JSONObject(raw)
                val candidates = mutableListOf<JSONObject>()
                when (parsed) {
                    is JSONArray -> {
                        for (i in 0 until parsed.length()) {
                            parsed.optJSONObject(i)?.let { candidates.add(it) }
                        }
                    }
                    is JSONObject -> {
                        candidates.add(parsed)
                        val graph = parsed.optJSONArray("@graph")
                        if (graph != null) {
                            for (i in 0 until graph.length()) {
                                graph.optJSONObject(i)?.let { candidates.add(it) }
                            }
                        }
                    }
                }
                for (item in candidates) {
                    val dp = item.optString("datePublished").takeIf { it.isNotBlank() }
                        ?: item.optString("dateCreated").takeIf { it.isNotBlank() }
                        ?: item.optString("uploadDate").takeIf { it.isNotBlank() }
                    if (dp != null) return dp
                }
            }
        }
        return null
    }

    private fun extractMetaContent(html: String, attrName: String, attrValue: String): String? {
        val escaped = Regex.escape(attrValue)
        val forward = Regex("(?is)<meta[^>]*$attrName=[\"']$escaped[\"'][^>]*content=[\"']([^\"']*)[\"'][^>]*>")
        val reverse = Regex("(?is)<meta[^>]*content=[\"']([^\"']*)[\"'][^>]*$attrName=[\"']$escaped[\"'][^>]*>")
        val raw = forward.find(html)?.groupValues?.get(1)
            ?: reverse.find(html)?.groupValues?.get(1)
            ?: return null
        return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString().trim().takeIf { it.isNotEmpty() }
    }

    private fun extractLinkRel(html: String, relValue: String): String? {
        val escaped = Regex.escape(relValue)
        val forward = Regex("(?is)<link[^>]*rel=[\"']$escaped[\"'][^>]*href=[\"']([^\"']*)[\"'][^>]*>")
        val reverse = Regex("(?is)<link[^>]*href=[\"']([^\"']*)[\"'][^>]*rel=[\"']$escaped[\"'][^>]*>")
        return forward.find(html)?.groupValues?.get(1)?.trim()
            ?: reverse.find(html)?.groupValues?.get(1)?.trim()
    }

    private fun extractTagText(html: String, tag: String): String? {
        val raw = Regex("(?is)<$tag[^>]*>(.*?)</$tag>").find(html)?.groupValues?.get(1) ?: return null
        return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString().trim().takeIf { it.isNotEmpty() }
    }

    private fun extractAttr(html: String, tag: String, attr: String): String? {
        return Regex("(?is)<$tag[^>]*\\s$attr=[\"']([^\"']*)[\"'][^>]*>")
            .find(html)?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun resolveUrl(href: String?, baseUrl: String): String? {
        if (href.isNullOrBlank()) return null
        return runCatching { URI(baseUrl).resolve(href).toString() }.getOrNull()
    }

    private companion object {
        const val MAX_REDIRECTS = 3
        const val TIMEOUT_MS = 10_000
        const val MAX_BODY_BYTES = 2 * 1024 * 1024
        const val MIN_TEXT_CHARS = 400
        const val MAX_TEXT_CHARS = 15_000
        const val USER_AGENT = "Mozilla/5.0 (compatible; SixQsBot/1.0; +https://sixqs.app/bot)"
    }
}

actual fun getArticleScraperDataSource() = module {
    single<ArticleScraperDataSource> { ArticleScraperDataSourceImpl() }
}
