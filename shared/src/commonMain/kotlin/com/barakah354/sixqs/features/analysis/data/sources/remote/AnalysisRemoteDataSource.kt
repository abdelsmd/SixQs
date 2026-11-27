package com.barakah354.sixqs.features.analysis.data.sources.remote

import com.barakah354.sixqs.data.DeltaSyncResponse
import com.barakah354.sixqs.features.analysis.data.entities.HistoryEntryEntity
import com.barakah354.sixqs.features.analysis.data.models.EnrichedAnalysis
import org.koin.core.module.Module

interface AnalysisRemoteDataSource {

    // ----------------------------- Shared Analysis Cache (`analyses/{analysisId}`)

    suspend fun getCachedAnalysis(analysisId: String): EnrichedAnalysis?

    suspend fun saveAnalysis(
        analysis: EnrichedAnalysis,
        urlHash: String,
        lang: String,
    )

    // ----------------------------- User History (`users/{accountId}/history/{historyId}`)

    suspend fun upsertHistoryEntry(entry: HistoryEntryEntity)

    suspend fun deleteHistoryEntry(accountId: String, historyId: String)

    suspend fun fetchUserHistory(accountId: String): List<HistoryEntryEntity>

    suspend fun fetchHistoryDelta(accountId: String, sinceTimestamp: Long): DeltaSyncResponse
}

expect fun getAnalysisRemoteDataSource(): Module
