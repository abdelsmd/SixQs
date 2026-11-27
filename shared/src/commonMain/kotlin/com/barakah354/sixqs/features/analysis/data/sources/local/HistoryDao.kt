package com.barakah354.sixqs.features.analysis.data.sources.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.barakah354.sixqs.features.analysis.data.entities.HistoryEntryEntity
import com.barakah354.sixqs.features.analysis.data.enums.SyncStatus
import com.barakah354.sixqs.features.analysis.data.relationships.HistoryWithAnalysis
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Transaction
    @Query(
        """
        SELECT * FROM history_entries
        WHERE accountId = :accountId AND isDeleted = 0
        ORDER BY lastViewedAt DESC, createdAt DESC
        """
    )
    fun observeHistoryForAccount(accountId: String): Flow<List<HistoryWithAnalysis>>

    @Transaction
    @Query(
        """
        SELECT h.* FROM history_entries h
        INNER JOIN analyses a ON h.analysisId = a.id
        WHERE h.accountId = :accountId
          AND h.isDeleted = 0
          AND (
              a.title LIKE '%' || :query || '%'
              OR a.sourceName LIKE '%' || :query || '%'
              OR a.oneLineSummary LIKE '%' || :query || '%'
          )
        ORDER BY h.lastViewedAt DESC, h.createdAt DESC
        """
    )
    fun searchHistoryForAccount(accountId: String, query: String): Flow<List<HistoryWithAnalysis>>

    @Query("SELECT COUNT(*) FROM history_entries WHERE accountId = :accountId")
    suspend fun countForAccount(accountId: String): Int

    @Query("SELECT * FROM history_entries WHERE accountId = :accountId AND analysisId = :analysisId LIMIT 1")
    suspend fun getHistoryEntry(accountId: String, analysisId: String): HistoryEntryEntity?

    @Upsert
    suspend fun upsertHistoryEntry(entry: HistoryEntryEntity)

    @Upsert
    suspend fun upsertHistoryEntries(entries: List<HistoryEntryEntity>)

    @Query(
        """
        UPDATE history_entries
        SET isBookmarked = :isBookmarked, updatedAt = :updatedAt, syncStatus = :syncStatus
        WHERE id = :historyId
        """
    )
    suspend fun setBookmarked(
        historyId: String,
        isBookmarked: Boolean,
        updatedAt: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
    )

    @Query("UPDATE history_entries SET lastViewedAt = :viewedAt WHERE id = :historyId")
    suspend fun updateLastViewedAt(historyId: String, viewedAt: Long)

    @Query(
        """
        UPDATE history_entries
        SET isDeleted = 1, updatedAt = :updatedAt, syncStatus = :syncStatus
        WHERE id = :historyId
        """
    )
    suspend fun markDeleted(
        historyId: String,
        updatedAt: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING_DELETE
    )

    @Query("SELECT * FROM history_entries WHERE accountId = :accountId AND syncStatus != :syncedStatus")
    suspend fun getPendingSyncEntries(
        accountId: String,
        syncedStatus: SyncStatus = SyncStatus.SYNCED
    ): List<HistoryEntryEntity>

    @Query("UPDATE history_entries SET syncStatus = :syncedStatus WHERE id = :historyId")
    suspend fun markSynced(
        historyId: String,
        syncedStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query("DELETE FROM history_entries WHERE id = :historyId")
    suspend fun hardDeleteById(historyId: String)

    @Query("DELETE FROM history_entries WHERE accountId = :accountId")
    suspend fun clearAccountHistory(accountId: String)
}
