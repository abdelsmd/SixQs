package com.barakah354.sixqs.data.config

/**
 * Provides runtime-configurable app settings backed by Firebase Remote Config
 * with in-code defaults for offline/initial startup and non-Firebase targets.
 */
interface AppRemoteConfig {
    val aiCloudModel: String
    val aiTemperature: Float
    val aiPromptVersion: String
    val initialFreeCredits: Int
    val privacyPolicyUrl: String
    val termsOfUseUrl: String
    val acceptedNewsDomains: Set<String>

    suspend fun fetchAndActivate()
}

object RemoteConfigDefaults {
    const val KEY_AI_CLOUD_MODEL = "ai_cloud_model"
    const val KEY_AI_TEMPERATURE = "ai_temperature"
    const val KEY_AI_PROMPT_VERSION = "ai_prompt_version"
    const val KEY_INITIAL_FREE_CREDITS = "initial_free_credits"
    const val KEY_PRIVACY_POLICY_URL = "privacy_policy_url"
    const val KEY_TERMS_OF_USE_URL = "terms_of_use_url"
    const val KEY_ACCEPTED_NEWS_DOMAINS = "accepted_news_domains"

    const val AI_CLOUD_MODEL = "gemini-3.6-flash"
    const val AI_TEMPERATURE = 0.2f
    const val AI_PROMPT_VERSION = "v1"
    const val INITIAL_FREE_CREDITS = 10
    const val PRIVACY_POLICY_URL = "https://sixqs.app/privacy"
    const val TERMS_OF_USE_URL = "https://sixqs.app/terms"

    const val ACCEPTED_NEWS_DOMAINS_RAW =
        // World & General News
        "reuters.com,apnews.com,bbc.com,bbc.co.uk,cnn.com,nytimes.com,washingtonpost.com," +
            "theguardian.com,aljazeera.com,aljazeera.net,npr.org,abcnews.go.com,nbcnews.com," +
            "cbsnews.com,usatoday.com,time.com,theatlantic.com,politico.com,axios.com,dw.com," +
            "france24.com,euronews.com,lemonde.fr,lefigaro.fr,liberation.fr,alarabiya.net," +
            "asharq.com,skynews.com,cbc.ca,abc.net.au,japantimes.co.jp,scmp.com," +
            "straitstimes.com,independent.co.uk,telegraph.co.uk," +
            // Finance & Business
            "bloomberg.com,ft.com,wsj.com,cnbc.com,forbes.com,businessinsider.com," +
            "economist.com,marketwatch.com,barrons.com,fortune.com,lesechos.fr,latribune.fr," +
            "investing.com,yahoo.com," +
            // Tech & Science
            "techcrunch.com,theverge.com,wired.com,arstechnica.com,engadget.com,zdnet.com," +
            "nature.com,scientificamerican.com,newscientist.com,technologyreview.com," +
            "01net.com,numerama.com," +
            // Sports
            "espn.com,skysports.com,bleacherreport.com,theathletic.com,goal.com,cbssports.com," +
            "foxsports.com,nbcsports.com,si.com,lequipe.fr,eurosport.com,marca.com,as.com," +
            "beinsports.com,kooora.com"

    val ACCEPTED_NEWS_DOMAINS: Set<String> = parseAcceptedDomains(ACCEPTED_NEWS_DOMAINS_RAW)

    fun parseAcceptedDomains(raw: String): Set<String> {
        val cleaned = raw.trim()
            .removePrefix("[")
            .removeSuffix("]")
        if (cleaned.isEmpty()) return emptySet()
        return cleaned.split(',', ';', '\n', '\r', ' ')
            .asSequence()
            .map { token ->
                token.trim()
                    .trim('"', '\'')
                    .lowercase()
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .substringBefore('/')
                    .removePrefix("www.")
            }
            .filter { it.isNotEmpty() && '.' in it }
            .toSet()
    }
}

class DefaultAppRemoteConfig : AppRemoteConfig {
    override val aiCloudModel: String = RemoteConfigDefaults.AI_CLOUD_MODEL
    override val aiTemperature: Float = RemoteConfigDefaults.AI_TEMPERATURE
    override val aiPromptVersion: String = RemoteConfigDefaults.AI_PROMPT_VERSION
    override val initialFreeCredits: Int = RemoteConfigDefaults.INITIAL_FREE_CREDITS
    override val privacyPolicyUrl: String = RemoteConfigDefaults.PRIVACY_POLICY_URL
    override val termsOfUseUrl: String = RemoteConfigDefaults.TERMS_OF_USE_URL
    override val acceptedNewsDomains: Set<String> = RemoteConfigDefaults.ACCEPTED_NEWS_DOMAINS

    override suspend fun fetchAndActivate() = Unit
}
