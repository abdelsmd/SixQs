package com.barakah354.sixqs.features.analysis.data.enums

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Confidence(val value: String) {
    @SerialName("explicit")
    EXPLICIT("explicit"),

    @SerialName("inferred")
    INFERRED("inferred"),

    @SerialName("not_stated")
    NOT_STATED("not_stated");

    companion object {
        fun fromValue(value: String): Confidence =
            entries.find { it.value == value } ?: NOT_STATED
    }
}