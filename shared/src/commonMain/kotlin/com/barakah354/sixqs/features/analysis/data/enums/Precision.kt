package com.barakah354.sixqs.features.analysis.data.enums

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Precision(val value: String) {
    @SerialName("exact_time")
    EXACT_TIME("exact_time"),

    @SerialName("date_only")
    DATE_ONLY("date_only"),

    @SerialName("month")
    MONTH("month"),

    @SerialName("year")
    YEAR("year"),

    @SerialName("vague")
    VAGUE("vague"),

    @SerialName("unknown")
    UNKNOWN("unknown");

    companion object {
        fun fromValue(value: String): Precision =
            entries.find { it.value == value } ?: UNKNOWN
    }
}