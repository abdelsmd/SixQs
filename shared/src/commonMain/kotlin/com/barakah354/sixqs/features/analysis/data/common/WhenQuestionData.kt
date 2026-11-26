package com.barakah354.sixqs.features.analysis.data.common

import androidx.room.Embedded
import com.barakah354.sixqs.features.analysis.data.enums.Precision

data class WhenQuestionData(
    @Embedded val base: QuestionBaseData,
    val eventDatetime: String? = null,
    val endDatetime: String? = null,
    val timezone: String? = null,
    val precision: Precision,
    val originalText: String
)