package com.barakah354.sixqs.features.analysis.data.utils

object UrlNormalizer {

    private val TRACKING_PARAM_PREFIXES = listOf(
        "utm_",
        "fbclid",
        "gclid",
        "dclid",
        "msclkid",
        "twclid",
        "igshid",
        "mc_cid",
        "mc_eid",
        "ref",
        "referrer",
        "ref_src",
        "ref_url",
        "cmp",
        "cmpid",
        "ocid",
        "ito",
        "at_medium",
        "at_campaign",
    )

    private val TRACKING_PARAMS_EXACT = setOf(
        "fbclid",
        "gclid",
        "dclid",
        "msclkid",
        "twclid",
        "igshid",
        "ref",
        "referrer",
        "ref_src",
        "ref_url",
        "cmpid",
        "ocid",
        "ito",
        "at_medium",
        "at_campaign",
        "mc_cid",
        "mc_eid",
        "s",
        "output",
    )

    /**
     * Normalizes an HTTP(S) URL: lowercases scheme & host, strips fragment, credentials,
     * default ports (:80 / :443), tracking parameters, sorts remaining query parameters,
     * and drops trailing slash on empty path. Returns null if invalid.
     */
    fun normalize(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null

        val schemeSplit = trimmed.split("://", limit = 2)
        if (schemeSplit.size != 2) return null

        val scheme = schemeSplit[0].lowercase()
        if (scheme != "http" && scheme != "https") return null

        val withoutFragment = schemeSplit[1].substringBefore('#')
        val authorityAndPath = withoutFragment.split('/', limit = 2)
        val authority = authorityAndPath[0]
        if (authority.isEmpty() || '@' in authority) return null

        val hostPort = authority.split(':', limit = 2)
        val host = hostPort[0].lowercase()
        if (host.isEmpty()) return null

        val port = hostPort.getOrNull(1)?.let { p ->
            when {
                scheme == "http" && p == "80" -> null
                scheme == "https" && p == "443" -> null
                p.isEmpty() -> null
                else -> p
            }
        }

        val rest = authorityAndPath.getOrNull(1) ?: ""
        val pathAndQuery = rest.split('?', limit = 2)
        val rawPath = if (pathAndQuery[0].isEmpty()) "" else "/${pathAndQuery[0]}"
        val rawQuery = pathAndQuery.getOrNull(1)

        val cleanedQuery = rawQuery?.let { query ->
            query.split('&')
                .asSequence()
                .filter { it.isNotEmpty() }
                .map { pair ->
                    val eqIdx = pair.indexOf('=')
                    if (eqIdx >= 0) pair.substring(0, eqIdx) to pair.substring(eqIdx + 1)
                    else pair to ""
                }
                .filterNot { (key, _) ->
                    val lower = key.lowercase()
                    TRACKING_PARAM_PREFIXES.any { lower.startsWith(it) } ||
                        lower in TRACKING_PARAMS_EXACT
                }
                .sortedWith(compareBy({ it.first }, { it.second }))
                .joinToString("&") { (k, v) -> if (v.isEmpty()) k else "$k=$v" }
                .takeIf { it.isNotEmpty() }
        }

        val path = if (rawPath == "/" && cleanedQuery == null) "" else rawPath
        val authorityNormalized = if (port != null) "$host:$port" else host
        val querySuffix = if (cleanedQuery != null) "?$cleanedQuery" else ""

        return "$scheme://$authorityNormalized$path$querySuffix"
    }

    fun extractHost(url: String): String {
        val afterScheme = url.substringAfter("://", url)
        return afterScheme.substringBefore('/').substringBefore(':').lowercase()
    }

    fun isAcceptedNewsDomain(url: String, acceptedDomains: Set<String>): Boolean {
        val normalized = normalize(url) ?: return false
        val host = extractHost(normalized).removePrefix("www.")
        return host.isNotEmpty() && acceptedDomains.any { domain ->
            host == domain || host.endsWith(".$domain")
        }
    }
}

expect fun sha256Hex(input: String): String
