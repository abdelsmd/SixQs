package com.barakah354.sixqs.features.analysis.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.barakah354.sixqs.features.analysis.data.enums.SyncStatus
import com.barakah354.sixqs.features.auth.data.entities.Account
import kotlinx.serialization.Serializable

/**
 * Junction / history link between an [Account] and an [AnalysisEntity].
 *
 * Mirrored to Firestore under `users/{accountId}/history/{id}`, while the
 * underlying [AnalysisEntity] can be stored/cached independently at `analyses/{analysisId}`.
 */
@Serializable
@Entity(
    tableName = "history_entries",
    foreignKeys = [
        ForeignKey(
            entity = Account::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AnalysisEntity::class,
            parentColumns = ["id"],
            childColumns = ["analysisId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["accountId"]),
        Index(value = ["analysisId"]),
        Index(value = ["accountId", "analysisId"], unique = true)
    ]
)
data class HistoryEntryEntity(
    @PrimaryKey val id: String,
    val accountId: String,
    val analysisId: String,
    val isBookmarked: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val lastViewedAt: Long = createdAt,
    val isDeleted: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)
