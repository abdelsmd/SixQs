package com.barakah354.sixqs.features.auth.data.enums

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class AuthProvider(val value: String) {
    @SerialName("anonymous")
    ANONYMOUS("anonymous"),

    @SerialName("email_password")
    EMAIL_PASSWORD("email_password"),

    @SerialName("google")
    GOOGLE("google"),

    @SerialName("apple")
    APPLE("apple");

    companion object {
        fun fromValue(value: String): AuthProvider =
            entries.find { it.value == value } ?: ANONYMOUS
    }
}