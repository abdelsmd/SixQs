package com.barakah354.sixqs.features.analysis.data.enums

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class QuestionKey(val value: String) {
    @SerialName("what")
    WHAT("what"),

    @SerialName("who")
    WHO("who"),

    @SerialName("when")
    WHEN("when"),

    @SerialName("where")
    WHERE("where"),

    @SerialName("why")
    WHY("why"),

    @SerialName("how")
    HOW("how");

    companion object {
        fun fromValue(value: String): QuestionKey =
            entries.find { it.value == value } ?: WHAT
    }
}