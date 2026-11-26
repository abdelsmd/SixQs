package com.barakah354.sixqs.features.analysis.data.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.barakah354.sixqs.features.analysis.data.common.QuestionBaseData
import com.barakah354.sixqs.features.analysis.data.common.WhenQuestionData

@Entity(tableName = "analyses")
data class AnalysisEntity(
    @PrimaryKey val id: String,
    val title: String,
    val oneLineSummary: String,
    val articleLanguage: String,
    val sourceName: String,
    val canonicalUrl: String,
    @Embedded(prefix = "what_") val what: QuestionBaseData,
    @Embedded(prefix = "who_") val who: QuestionBaseData,
    @Embedded(prefix = "when_") val whenQuestion: WhenQuestionData,
    @Embedded(prefix = "where_") val where: QuestionBaseData,
    @Embedded(prefix = "why_") val why: QuestionBaseData,
    @Embedded(prefix = "how_") val how: QuestionBaseData,
    val createdAt: Long = 0L
)