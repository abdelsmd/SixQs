package com.barakah354.sixqs.data.config

import com.barakah354.sixqs.utils.firebase.awaitResult
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

/**
 * Android implementation of [AppRemoteConfig] backed by Firebase Remote Config
 * with in-code defaults from [RemoteConfigDefaults].
 */
class AndroidAppRemoteConfig(
    private val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig,
) : AppRemoteConfig {

    init {
        remoteConfig.setConfigSettingsAsync(
            remoteConfigSettings {
                minimumFetchIntervalInSeconds = MIN_FETCH_INTERVAL_SECONDS
            }
        )
        remoteConfig.setDefaultsAsync(
            mapOf(
                RemoteConfigDefaults.KEY_AI_CLOUD_MODEL to RemoteConfigDefaults.AI_CLOUD_MODEL,
                RemoteConfigDefaults.KEY_AI_TEMPERATURE to RemoteConfigDefaults.AI_TEMPERATURE.toDouble(),
                RemoteConfigDefaults.KEY_AI_PROMPT_VERSION to RemoteConfigDefaults.AI_PROMPT_VERSION,
                RemoteConfigDefaults.KEY_INITIAL_FREE_CREDITS to RemoteConfigDefaults.INITIAL_FREE_CREDITS.toLong(),
                RemoteConfigDefaults.KEY_PRIVACY_POLICY_URL to RemoteConfigDefaults.PRIVACY_POLICY_URL,
                RemoteConfigDefaults.KEY_TERMS_OF_USE_URL to RemoteConfigDefaults.TERMS_OF_USE_URL,
                RemoteConfigDefaults.KEY_ACCEPTED_NEWS_DOMAINS to RemoteConfigDefaults.ACCEPTED_NEWS_DOMAINS_RAW,
            )
        )
    }

    override val aiCloudModel: String
        get() = remoteConfig.getString(RemoteConfigDefaults.KEY_AI_CLOUD_MODEL)
            .trim()
            .takeIf { it.isNotEmpty() }
            ?: RemoteConfigDefaults.AI_CLOUD_MODEL

    override val aiTemperature: Float
        get() = remoteConfig.getDouble(RemoteConfigDefaults.KEY_AI_TEMPERATURE)
            .toFloat()
            .takeIf { it in 0f..2f }
            ?: RemoteConfigDefaults.AI_TEMPERATURE

    override val aiPromptVersion: String
        get() = remoteConfig.getString(RemoteConfigDefaults.KEY_AI_PROMPT_VERSION)
            .trim()
            .takeIf { it.isNotEmpty() }
            ?: RemoteConfigDefaults.AI_PROMPT_VERSION

    override val initialFreeCredits: Int
        get() = remoteConfig.getLong(RemoteConfigDefaults.KEY_INITIAL_FREE_CREDITS)
            .toInt()
            .takeIf { it >= 0 }
            ?: RemoteConfigDefaults.INITIAL_FREE_CREDITS

    override val privacyPolicyUrl: String
        get() = remoteConfig.getString(RemoteConfigDefaults.KEY_PRIVACY_POLICY_URL)
            .trim()
            .takeIf { it.isNotEmpty() }
            ?: RemoteConfigDefaults.PRIVACY_POLICY_URL

    override val termsOfUseUrl: String
        get() = remoteConfig.getString(RemoteConfigDefaults.KEY_TERMS_OF_USE_URL)
            .trim()
            .takeIf { it.isNotEmpty() }
            ?: RemoteConfigDefaults.TERMS_OF_USE_URL

    override val acceptedNewsDomains: Set<String>
        get() = RemoteConfigDefaults.parseAcceptedDomains(
            remoteConfig.getString(RemoteConfigDefaults.KEY_ACCEPTED_NEWS_DOMAINS)
        ).ifEmpty { RemoteConfigDefaults.ACCEPTED_NEWS_DOMAINS }

    override suspend fun fetchAndActivate() {
        withTimeoutOrNull(FETCH_TIMEOUT_MS.milliseconds) {
            runCatching { remoteConfig.fetchAndActivate().awaitResult() }
        }
    }

    private companion object {
        const val MIN_FETCH_INTERVAL_SECONDS = 3_600L
        const val FETCH_TIMEOUT_MS = 3_000L
    }
}
