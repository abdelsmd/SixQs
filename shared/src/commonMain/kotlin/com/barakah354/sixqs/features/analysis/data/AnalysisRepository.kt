package com.barakah354.sixqs.features.analysis.data

import com.barakah354.sixqs.common.runSuspendCatching
import com.barakah354.sixqs.data.preferences.AppPrefDataSource
import com.barakah354.sixqs.features.analysis.data.ai.AnalysisPromptBuilder
import com.barakah354.sixqs.features.analysis.data.entities.HistoryEntryEntity
import com.barakah354.sixqs.features.analysis.data.enums.SyncStatus
import com.barakah354.sixqs.features.analysis.data.relationships.AnalysisWithDetails
import com.barakah354.sixqs.features.analysis.data.relationships.HistoryWithAnalysis
import com.barakah354.sixqs.features.analysis.data.sources.local.AnalysisLocalDataSource
import com.barakah354.sixqs.features.analysis.data.sources.remote.AnalysisAiDataSource
import com.barakah354.sixqs.features.analysis.data.sources.remote.AnalysisEnrichmentDataSource
import com.barakah354.sixqs.features.analysis.data.sources.remote.AnalysisRemoteDataSource
import com.barakah354.sixqs.features.analysis.data.sources.remote.ArticleScraperDataSource
import com.barakah354.sixqs.features.analysis.data.sources.remote.InferenceStrategy
import com.barakah354.sixqs.features.analysis.data.utils.UrlNormalizer
import com.barakah354.sixqs.features.analysis.data.utils.sha256Hex
import com.barakah354.sixqs.features.app.exceptions.BadRequestException
import com.barakah354.sixqs.features.app.exceptions.InsufficientCreditsException
import com.barakah354.sixqs.features.app.exceptions.ValidationException
import com.barakah354.sixqs.features.auth.data.AuthRepository
import com.barakah354.sixqs.features.auth.data.sources.local.UserPrefDataSource
import com.barakah354.sixqs.utils.SyncCallWrapper
import com.barakah354.sixqs.utils.Synced
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlin.time.Clock
import com.barakah354.sixqs.utils.SyncStatus as WrapperSyncStatus

class AnalysisRepository(
    private val scraperDataSource: ArticleScraperDataSource,
    private val aiDataSource: AnalysisAiDataSource,
    private val enrichmentDataSource: AnalysisEnrichmentDataSource,
    private val remoteDataSource: AnalysisRemoteDataSource,
    private val localDataSource: AnalysisLocalDataSource,
    private val userPrefDataSource: UserPrefDataSource,
    private val appPrefDataSource: AppPrefDataSource,
    private val syncCallWrapper: SyncCallWrapper,
    private val authRepository: AuthRepository,
) {

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Full SixQs analysis pipeline:
     * 1. Validate & normalize URL + language.
     * 2. Check local Room cache for the normalized URL.
     * 3. Fetch & extract article HTML (SSRF-safe, redirect-safe).
     * 4. Re-check local Room & Firestore cache using canonical URL hash + language.
     * 5. Run Firebase AI Logic (Hybrid / On-Device / Cloud) with strict JSON schema.
     * 6. Enrich people (Wikipedia + Wikidata) and places (Wikipedia + Nominatim).
     * 7. Persist locally in Room, link to user history, and sync to Firestore.
     */
    suspend fun analyzeUrl(
        rawUrl: String,
        lang: String = userPrefDataSource.getPreferredLanguage() ?: "en",
        inferenceStrategy: InferenceStrategy = InferenceStrategy.ONLY_IN_CLOUD,
    ): Result<AnalysisWithDetails> = runSuspendCatching {
        val cleanLang = lang.lowercase().trim()
        if (cleanLang !in AnalysisPromptBuilder.ALLOWED_LANGS) {
            throw ValidationException(errors = mapOf("lang" to "Language must be one of en, fr, ar"))
        }

        val normalizedUrl = UrlNormalizer.normalize(rawUrl)
            ?: throw ValidationException(errors = mapOf("url" to "Enter a valid http(s) article link"))

        val now = nowMillis()
        val initialHash = sha256Hex(normalizedUrl)
        val initialAnalysisId = "${initialHash}_$cleanLang"

        // Fast local cache hit before scraping
        localDataSource.getAnalysisById(initialAnalysisId)?.let { cachedLocal ->
            linkHistoryAndSyncBestEffort(analysisId = cachedLocal.analysis.id, now = now)
            return@runSuspendCatching cachedLocal
        }

        // Ensure the user has at least 1 credit before fetching from Firestore or calling AI
        if (authRepository.getCredits() <= 0) {
            throw InsufficientCreditsException()
        }

        // 1. Fetch & extract article
        val extracted = scraperDataSource.fetchAndExtract(normalizedUrl)
        val canonicalRaw = extracted.canonicalUrl ?: normalizedUrl
        val canonicalUrl = UrlNormalizer.normalize(canonicalRaw) ?: canonicalRaw
        val urlHash = sha256Hex(canonicalUrl)
        val analysisId = "${urlHash}_$cleanLang"
        val sourceName = extracted.siteName ?: UrlNormalizer.extractHost(canonicalUrl)
        val publishDate = extracted.publishedAt ?: "unknown"

        // 2. Check local cache with canonical URL
        localDataSource.getAnalysisById(analysisId)?.let { cachedLocal ->
            linkHistoryAndSyncBestEffort(analysisId = cachedLocal.analysis.id, now = now)
            return@runSuspendCatching cachedLocal
        }

        // 3. Check Firestore remote cache (bounded timeout so slow network never blocks)
        val remoteCached = withTimeoutOrNull(REMOTE_CACHE_TIMEOUT_MS) {
            runCatching { remoteDataSource.getCachedAnalysis(analysisId) }.getOrNull()
        }

        if (remoteCached != null) {
            val savedLocal = localDataSource.saveAnalysis(remoteCached, createdAt = now)
            deductCreditInBackground()
            linkHistoryAndSyncBestEffort(analysisId = savedLocal.analysis.id, now = now)
            return@runSuspendCatching savedLocal
        }

        // 4. Hybrid AI analysis: run relevance guard & oneLineSummary on-device if enabled & available;
        //    otherwise run everything remotely.
        val useOnDevice = appPrefDataSource.isOnDeviceAiEnabled() && aiDataSource.isOnDeviceAvailable()
        if (useOnDevice) {
            val isRelevant = aiDataSource.checkArticleRelevanceOnDevice(
                title = extracted.title,
                text = extracted.text,
            )
            if (!isRelevant) {
                throw BadRequestException("This page does not appear to be a readable news article.")
            }
        }

        val rawAnalysis = if (useOnDevice) {
            coroutineScope {
                val onDeviceSummaryDeferred = async {
                    aiDataSource.generateOneLineSummaryOnDevice(
                        title = extracted.title,
                        text = extracted.text,
                        outputLang = cleanLang,
                    )
                }
                val remoteRaw = aiDataSource.analyzeArticle(
                    source = sourceName,
                    publishedDate = publishDate,
                    title = extracted.title,
                    text = extracted.text,
                    outputLang = cleanLang,
                    inferenceStrategy = InferenceStrategy.ONLY_IN_CLOUD,
                )
                val onDeviceSummary = onDeviceSummaryDeferred.await()
                if (!onDeviceSummary.isNullOrBlank()) {
                    remoteRaw.copy(oneLineSummary = onDeviceSummary)
                } else {
                    remoteRaw
                }
            }
        } else {
            aiDataSource.analyzeArticle(
                source = sourceName,
                publishedDate = publishDate,
                title = extracted.title,
                text = extracted.text,
                outputLang = cleanLang,
                inferenceStrategy = inferenceStrategy,
            )
        }

        // 5. Enrich people & places
        val enriched = enrichmentDataSource.enrich(
            analysisId = analysisId,
            raw = rawAnalysis,
            lang = cleanLang,
            canonicalUrl = canonicalUrl,
            sourceName = sourceName,
        )

        // 6. Save locally + deduct 1 credit + link history + sync to Firestore in background
        val savedLocal = localDataSource.saveAnalysis(enriched, createdAt = now)
        deductCreditInBackground()
        linkHistoryLocalAndSyncInBackground(
            analysisId = savedLocal.analysis.id,
            enriched = enriched,
            urlHash = urlHash,
            lang = cleanLang,
            now = now,
        )

        savedLocal
    }

    // ----------------------------- History & Queries

    fun observeSyncedHistory(force: Boolean = false): Flow<Synced<List<HistoryWithAnalysis>>> {
        val accountId = userPrefDataSource.getUserId()
            ?: return flowOf(Synced(emptyList(), WrapperSyncStatus.Idle))

        val syncKey = "history_$accountId"
        return syncCallWrapper.flow(
            syncKey = syncKey,
            ttl = SyncCallWrapper.TTL_SHORT,
            force = force,
            fetchRemote = { lastSync ->
                syncPendingHistoryBestEffort(accountId)
                val effectiveLastSync = if (localDataSource.countHistoryForAccount(accountId) == 0) {
                    appPrefDataSource.setLastSyncTimestamp(syncKey, -1L)
                    0L
                } else {
                    lastSync
                }
                remoteDataSource.fetchHistoryDelta(accountId = accountId, sinceTimestamp = effectiveLastSync)
            },
            saveLocal = { itemsMap ->
                val rawList = itemsMap[ENTITY_HISTORY].orEmpty()
                if (rawList.isEmpty()) return@flow

                val entries = rawList.mapNotNull { element ->
                    runCatching { Json.decodeFromJsonElement<HistoryEntryEntity>(element) }.getOrNull()
                }
                for (entry in entries) {
                    if (localDataSource.getAnalysisById(entry.analysisId) == null) {
                        val remoteAnalysis = remoteDataSource.getCachedAnalysis(entry.analysisId)
                        if (remoteAnalysis != null) {
                            localDataSource.saveAnalysis(remoteAnalysis, createdAt = entry.createdAt)
                        }
                    }
                }
                val validEntries = entries.filter { localDataSource.getAnalysisById(it.analysisId) != null }
                if (validEntries.isNotEmpty()) {
                    localDataSource.upsertHistoryEntries(validEntries)
                }
            },
            deleteLocal = { deletedMap ->
                deletedMap[ENTITY_HISTORY].orEmpty().forEach { historyId ->
                    localDataSource.hardDeleteHistoryById(historyId)
                }
            },
            getLocal = {
                localDataSource.observeHistory(accountId)
            },
        )
    }

    fun observeHistory(): Flow<List<HistoryWithAnalysis>> {
        val accountId = userPrefDataSource.getUserId() ?: return flowOf(emptyList())
        return localDataSource.observeHistory(accountId)
    }

    fun searchHistory(query: String): Flow<List<HistoryWithAnalysis>> {
        val accountId = userPrefDataSource.getUserId() ?: return flowOf(emptyList())
        return if (query.isBlank()) {
            localDataSource.observeHistory(accountId)
        } else {
            localDataSource.searchHistory(accountId, query.trim())
        }
    }

    suspend fun getAnalysisById(analysisId: String): AnalysisWithDetails? =
        localDataSource.getAnalysisById(analysisId)

    suspend fun toggleBookmark(historyId: String, isBookmarked: Boolean): Result<Unit> =
        runSuspendCatching {
            val now = nowMillis()
            localDataSource.setBookmarked(historyId, isBookmarked, now)
            val accountId = userPrefDataSource.getUserId()
            if (accountId != null) {
                syncPendingHistoryBestEffort(accountId)
            }
        }

    suspend fun deleteHistoryItem(historyId: String): Result<Unit> =
        runSuspendCatching {
            val now = nowMillis()
            localDataSource.markDeleted(historyId, now)
            val accountId = userPrefDataSource.getUserId()
            if (accountId != null) {
                runCatching {
                    remoteDataSource.deleteHistoryEntry(accountId, historyId)
                    localDataSource.markHistorySynced(historyId)
                }
            }
        }

    suspend fun syncHistoryWithRemote(): Result<Unit> = runSuspendCatching {
        val accountId = userPrefDataSource.getUserId() ?: return@runSuspendCatching
        syncPendingHistoryBestEffort(accountId)

        val remoteEntries = remoteDataSource.fetchUserHistory(accountId)
        for (entry in remoteEntries) {
            if (localDataSource.getAnalysisById(entry.analysisId) == null) {
                val remoteAnalysis = remoteDataSource.getCachedAnalysis(entry.analysisId)
                if (remoteAnalysis != null) {
                    localDataSource.saveAnalysis(remoteAnalysis, createdAt = entry.createdAt)
                }
            }
        }
        localDataSource.upsertHistoryEntries(remoteEntries)
    }

    // ----------------------------- Helpers

    private fun deductCreditInBackground() {
        syncScope.launch {
            authRepository.deductCredit()
        }
    }

    private suspend fun linkHistoryLocalAndSyncInBackground(
        analysisId: String,
        enriched: com.barakah354.sixqs.features.analysis.data.models.EnrichedAnalysis,
        urlHash: String,
        lang: String,
        now: Long,
    ) {
        val accountId = userPrefDataSource.getUserId()
        val entry = if (accountId != null) {
            localDataSource.linkHistory(accountId = accountId, analysisId = analysisId, now = now)
        } else {
            null
        }
        syncScope.launch {
            runCatching {
                remoteDataSource.saveAnalysis(
                    analysis = enriched,
                    urlHash = urlHash,
                    lang = lang,
                )
            }
            if (entry != null) {
                runCatching {
                    remoteDataSource.upsertHistoryEntry(entry)
                    localDataSource.markHistorySynced(entry.id)
                }
            }
        }
    }

    private suspend fun linkHistoryAndSyncBestEffort(analysisId: String, now: Long) {
        val accountId = userPrefDataSource.getUserId() ?: return
        val entry = localDataSource.linkHistory(accountId = accountId, analysisId = analysisId, now = now)
        syncScope.launch {
            runCatching {
                remoteDataSource.upsertHistoryEntry(entry)
                localDataSource.markHistorySynced(entry.id)
            }
        }
    }

    private suspend fun syncPendingHistoryBestEffort(accountId: String) {
        val pending = localDataSource.getPendingSyncEntries(accountId)
        for (entry in pending) {
            runCatching {
                when (entry.syncStatus) {
                    SyncStatus.PENDING_UPLOAD -> remoteDataSource.upsertHistoryEntry(entry)
                    SyncStatus.PENDING_DELETE -> remoteDataSource.deleteHistoryEntry(accountId, entry.id)
                    SyncStatus.SYNCED -> Unit
                }
                localDataSource.markHistorySynced(entry.id)
            }
        }
    }

    private fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

    private companion object {
        const val ENTITY_HISTORY = "history"
        const val REMOTE_CACHE_TIMEOUT_MS = 4_000L
    }
}
