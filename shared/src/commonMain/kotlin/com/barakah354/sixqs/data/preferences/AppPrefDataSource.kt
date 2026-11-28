package com.barakah354.sixqs.data.preferences

import com.russhwolf.settings.Settings

class AppPrefDataSource(private val settings: Settings) {

    fun setLastSyncTimestamp(entity: String, timestamp: Long) {
        settings.putLong("SYNC_${entity}", timestamp)
    }

    fun getLastSyncTimestamp(entity: String): Long {
        return settings.getLong("SYNC_${entity}", -1L)
    }

    fun isOnDeviceAiEnabled(): Boolean {
        return settings.getBoolean(KEY_ON_DEVICE_AI_ENABLED, true)
    }

    fun setOnDeviceAiEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_ON_DEVICE_AI_ENABLED, enabled)
    }

    private companion object {
        const val KEY_ON_DEVICE_AI_ENABLED = "PREF_ON_DEVICE_AI_ENABLED"
    }
}