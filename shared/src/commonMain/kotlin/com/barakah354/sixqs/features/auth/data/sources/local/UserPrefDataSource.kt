package com.barakah354.sixqs.features.auth.data.sources.local

import com.russhwolf.settings.Settings
import com.russhwolf.settings.get

class UserPrefDataSource(private val settings: Settings) {

    fun setUserId(userId: String?) {
        if (userId == null) settings.remove("USER_ID")
        else settings.putString("USER_ID", userId)
    }

    fun getUserId(): String? {
        return settings.get<String>("USER_ID")
    }

    fun setPreferredLanguage(language: String?) {
        if (language == null) settings.remove("PREFERRED_LANGUAGE")
        else settings.putString("PREFERRED_LANGUAGE", language)
    }

    fun getPreferredLanguage(): String? {
        return settings.get<String>("PREFERRED_LANGUAGE")
    }


}