package com.barakah354.sixqs.features.auth.data.enums

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ThemePreference(val value: String) {
    @SerialName("system")
    SYSTEM("system"),

    @SerialName("light")
    LIGHT("light"),

    @SerialName("dark")
    DARK("dark");

    companion object {
        fun fromValue(value: String): ThemePreference =
            entries.find { it.value == value } ?: SYSTEM
    }
}