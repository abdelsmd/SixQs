package com.barakah354.sixqs.features.analysis.data.common

import com.barakah354.sixqs.features.analysis.data.enums.Confidence

data class QuestionBaseData(
    val headline: String,
    val details: String,
    val confidence: Confidence,
    val notStatedNote: String? = null
)