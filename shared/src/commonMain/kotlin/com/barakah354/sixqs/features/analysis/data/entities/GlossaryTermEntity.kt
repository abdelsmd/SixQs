package com.barakah354.sixqs.features.analysis.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.barakah354.sixqs.features.analysis.data.enums.QuestionKey

@Entity(
    tableName = "analysis_glossary_terms",
    foreignKeys = [
        ForeignKey(
            entity = AnalysisEntity::class,
            parentColumns = ["id"],
            childColumns = ["analysisId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["analysisId", "questionKey"])]
)
data class GlossaryTermEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val analysisId: String,
    val questionKey: QuestionKey,
    val term: String,
    val simpleExplanation: String
)