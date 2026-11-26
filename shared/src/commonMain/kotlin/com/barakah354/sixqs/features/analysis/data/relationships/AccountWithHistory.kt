package com.barakah354.sixqs.features.analysis.data.relationships

import androidx.room.Embedded
import androidx.room.Relation
import com.barakah354.sixqs.features.analysis.data.entities.HistoryEntryEntity
import com.barakah354.sixqs.features.auth.data.entities.Account

/**
 * An [Account] joined with all of its [HistoryWithAnalysis] items.
 */
data class AccountWithHistory(
    @Embedded val account: Account,
    @Relation(
        entity = HistoryEntryEntity::class,
        parentColumn = "id",
        entityColumn = "accountId"
    )
    val history: List<HistoryWithAnalysis>
)
