package com.barakah354.sixqs.features.analysis.data.sources.local

import com.barakah354.sixqs.features.analysis.data.entities.HistoryEntryEntity
import com.barakah354.sixqs.features.analysis.data.enums.SyncStatus
import com.barakah354.sixqs.features.analysis.data.mappers.AnalysisMapper
import com.barakah354.sixqs.features.analysis.data.models.EnrichedAnalysis
import com.barakah354.sixqs.features.analysis.data.relationships.AnalysisWithDetails
import com.barakah354.sixqs.features.analysis.data.relationships.HistoryWithAnalysis
import kotlinx.coroutines.flow.Flow

class AnalysisLocalDataSource(
    private val analysisDao: AnalysisDao,
    private val historyDao: HistoryDao,
) {

    // ----------------------------- Analysis Cache

    suspend fun getAnalysisById(analysisId: String): AnalysisWithDetails? =
        analysisDao.getAnalysisById(analysisId)

    suspend fun saveAnalysis(
        enriched: EnrichedAnalysis,
        createdAt: Long,
    ): AnalysisWithDetails {
        val analysisEntity = AnalysisMapper.toAnalysisEntity(enriched, createdAt)
        val peopleWithSocials = AnalysisMapper.toPeopleWithSocials(enriched)
        val places = AnalysisMapper.toPlaceEntities(enriched)
        val glossaryTerms = AnalysisMapper.toGlossaryEntities(enriched)

        analysisDao.insertFullAnalysis(
            analysis = analysisEntity,
            peopleWithSocials = peopleWithSocials,
            places = places,
            glossaryTerms = glossaryTerms,
        )

        return analysisDao.getAnalysisById(enriched.id)
            ?: error("Failed to load saved analysis ${enriched.id}")
    }

    // ----------------------------- History

    fun observeHistory(accountId: String): Flow<List<HistoryWithAnalysis>> =
        historyDao.observeHistoryForAccount(accountId)

    fun searchHistory(accountId: String, query: String): Flow<List<HistoryWithAnalysis>> =
        historyDao.searchHistoryForAccount(accountId, query)

    suspend fun countHistoryForAccount(accountId: String): Int =
        historyDao.countForAccount(accountId)

    suspend fun linkHistory(
        accountId: String,
        analysisId: String,
        now: Long,
    ): HistoryEntryEntity {
        val existing = historyDao.getHistoryEntry(accountId, analysisId)
        val entry = if (existing != null) {
            existing.copy(
                lastViewedAt = now,
                updatedAt = now,
                isDeleted = false,
                syncStatus = SyncStatus.PENDING_UPLOAD,
            )
        } else {
            HistoryEntryEntity(
                id = "${accountId}_${analysisId}",
                accountId = accountId,
                analysisId = analysisId,
                isBookmarked = false,
                createdAt = now,
                updatedAt = now,
                lastViewedAt = now,
                isDeleted = false,
                syncStatus = SyncStatus.PENDING_UPLOAD,
            )
        }
        historyDao.upsertHistoryEntry(entry)
        return entry
    }

    suspend fun setBookmarked(historyId: String, isBookmarked: Boolean, now: Long) {
        historyDao.setBookmarked(historyId = historyId, isBookmarked = isBookmarked, updatedAt = now)
    }

    suspend fun markDeleted(historyId: String, now: Long) {
        historyDao.markDeleted(historyId = historyId, updatedAt = now)
    }

    suspend fun hardDeleteHistoryById(historyId: String) {
        historyDao.hardDeleteById(historyId)
    }

    suspend fun upsertHistoryEntries(entries: List<HistoryEntryEntity>) {
        historyDao.upsertHistoryEntries(entries)
    }

    suspend fun markHistorySynced(historyId: String) {
        historyDao.markSynced(historyId)
    }

    suspend fun getPendingSyncEntries(accountId: String): List<HistoryEntryEntity> =
        historyDao.getPendingSyncEntries(accountId)
}
