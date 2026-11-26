package com.barakah354.sixqs.data.preferences

import com.russhwolf.settings.Settings

class AppPrefDataSource(private val settings: Settings) {

    fun setLastSyncTimestamp(entity: String, timestamp: Long) {
        settings.putLong("SYNC_${entity}", timestamp)
    }

    fun getLastSyncTimestamp(entity: String): Long {
        return settings.getLong("SYNC_${entity}", -1L)
    }

}