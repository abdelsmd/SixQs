package com.barakah354.sixqs.features.analysis.data.relationships

import androidx.room.Embedded
import androidx.room.Relation
import com.barakah354.sixqs.features.analysis.data.entities.AnalysisEntity
import com.barakah354.sixqs.features.analysis.data.entities.HistoryEntryEntity

/**
 * A user's history entry joined with the full [AnalysisWithDetails] graph.
 */
data class HistoryWithAnalysis(
    @Embedded val historyEntry: HistoryEntryEntity,
    @Relation(
        entity = AnalysisEntity::class,
        parentColumn = "analysisId",
        entityColumn = "id"
    )
    val analysis: AnalysisWithDetails
)
