package com.barakah354.sixqs.features.analysis.data.sources.remote

import com.barakah354.sixqs.data.DeltaSyncResponse
import com.barakah354.sixqs.data.config.AppRemoteConfig
import com.barakah354.sixqs.data.config.DefaultAppRemoteConfig
import com.barakah354.sixqs.features.analysis.data.entities.HistoryEntryEntity
import com.barakah354.sixqs.features.analysis.data.enums.SyncStatus
import com.barakah354.sixqs.features.analysis.data.models.EnrichedAnalysis
import com.barakah354.sixqs.utils.firebase.awaitResult
import com.barakah354.sixqs.utils.firebase.safeFirebaseCall
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import org.koin.dsl.module

class AnalysisRemoteDataSourceImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val appRemoteConfig: AppRemoteConfig = DefaultAppRemoteConfig(),
) : AnalysisRemoteDataSource {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val analysesCollection
        get() = firestore.collection(ANALYSES_COLLECTION)

    private fun userHistoryCollection(accountId: String) =
        firestore.collection(USERS_COLLECTION)
            .document(accountId)
            .collection(HISTORY_SUBCOLLECTION)

    // ----------------------------- Shared Analysis Cache

    override suspend fun getCachedAnalysis(analysisId: String): EnrichedAnalysis? = safeFirebaseCall {
        val docRef = analysesCollection.document(analysisId)
        val snapshot = docRef.get().awaitResult()
        if (!snapshot.exists()) return@safeFirebaseCall null

        val payloadJson = snapshot.getString(FIELD_PAYLOAD_JSON) ?: return@safeFirebaseCall null
        val analysis = runCatching {
            json.decodeFromString<EnrichedAnalysis>(payloadJson)
        }.getOrNull() ?: return@safeFirebaseCall null

        // Best-effort hit count increment
        runCatching {
            docRef.update(FIELD_HIT_COUNT, FieldValue.increment(1L)).awaitResult()
        }

        analysis
    }

    override suspend fun saveAnalysis(
        analysis: EnrichedAnalysis,
        urlHash: String,
        lang: String,
    ): Unit = safeFirebaseCall {
        val now = System.currentTimeMillis()
        val payloadJson = json.encodeToString(EnrichedAnalysis.serializer(), analysis)
        val data = hashMapOf<String, Any?>(
            FIELD_ID to analysis.id,
            FIELD_URL_HASH to urlHash,
            FIELD_LANG to lang,
            FIELD_TITLE to analysis.title,
            FIELD_SOURCE_NAME to analysis.sourceName,
            FIELD_CANONICAL_URL to analysis.canonicalUrl,
            FIELD_PAYLOAD_JSON to payloadJson,
            FIELD_MODEL to appRemoteConfig.aiCloudModel,
            FIELD_PROMPT_VERSION to appRemoteConfig.aiPromptVersion,
            FIELD_HIT_COUNT to 1L,
            FIELD_UPDATED_AT to now,
        )
        analysesCollection.document(analysis.id)
            .set(data, SetOptions.merge())
            .awaitResult()
    }

    // ----------------------------- User History

    override suspend fun upsertHistoryEntry(entry: HistoryEntryEntity): Unit = safeFirebaseCall {
        val data = hashMapOf<String, Any?>(
            FIELD_ID to entry.id,
            FIELD_ACCOUNT_ID to entry.accountId,
            FIELD_ANALYSIS_ID to entry.analysisId,
            FIELD_IS_BOOKMARKED to entry.isBookmarked,
            FIELD_CREATED_AT to entry.createdAt,
            FIELD_UPDATED_AT to entry.updatedAt,
            FIELD_LAST_VIEWED_AT to entry.lastViewedAt,
            FIELD_IS_DELETED to entry.isDeleted,
        )
        userHistoryCollection(entry.accountId)
            .document(entry.id)
            .set(data, SetOptions.merge())
            .awaitResult()
    }

    override suspend fun deleteHistoryEntry(accountId: String, historyId: String): Unit =
        safeFirebaseCall {
            val now = System.currentTimeMillis()
            userHistoryCollection(accountId)
                .document(historyId)
                .set(
                    mapOf(
                        FIELD_IS_DELETED to true,
                        FIELD_UPDATED_AT to now,
                    ),
                    SetOptions.merge(),
                )
                .awaitResult()
        }

    override suspend fun fetchUserHistory(accountId: String): List<HistoryEntryEntity> =
        safeFirebaseCall {
            val snapshot = userHistoryCollection(accountId)
                .whereEqualTo(FIELD_IS_DELETED, false)
                .get()
                .awaitResult()

            snapshot.documents.mapNotNull { doc ->
                val analysisId = doc.getString(FIELD_ANALYSIS_ID) ?: return@mapNotNull null
                val createdAt = doc.getLong(FIELD_CREATED_AT) ?: 0L
                val updatedAt = doc.getLong(FIELD_UPDATED_AT) ?: createdAt
                HistoryEntryEntity(
                    id = doc.id,
                    accountId = accountId,
                    analysisId = analysisId,
                    isBookmarked = doc.getBoolean(FIELD_IS_BOOKMARKED) ?: false,
                    createdAt = createdAt,
                    updatedAt = updatedAt,
                    lastViewedAt = doc.getLong(FIELD_LAST_VIEWED_AT) ?: createdAt,
                    isDeleted = doc.getBoolean(FIELD_IS_DELETED) ?: false,
                    syncStatus = SyncStatus.SYNCED,
                )
            }
        }

    override suspend fun fetchHistoryDelta(
        accountId: String,
        sinceTimestamp: Long,
    ): DeltaSyncResponse = safeFirebaseCall {
        val query = if (sinceTimestamp > 0L) {
            userHistoryCollection(accountId).whereGreaterThan(FIELD_UPDATED_AT, sinceTimestamp)
        } else {
            userHistoryCollection(accountId)
        }
        val snapshot = query.get().awaitResult()
        val serverTime = System.currentTimeMillis()

        val upserts = mutableListOf<kotlinx.serialization.json.JsonElement>()
        val deletes = mutableListOf<String>()

        for (doc in snapshot.documents) {
            val isDeleted = doc.getBoolean(FIELD_IS_DELETED) ?: false
            if (isDeleted) {
                deletes.add(doc.id)
                continue
            }
            val analysisId = doc.getString(FIELD_ANALYSIS_ID) ?: continue
            val createdAt = doc.getLong(FIELD_CREATED_AT) ?: 0L
            val updatedAt = doc.getLong(FIELD_UPDATED_AT) ?: createdAt
            val entry = HistoryEntryEntity(
                id = doc.id,
                accountId = accountId,
                analysisId = analysisId,
                isBookmarked = doc.getBoolean(FIELD_IS_BOOKMARKED) ?: false,
                createdAt = createdAt,
                updatedAt = updatedAt,
                lastViewedAt = doc.getLong(FIELD_LAST_VIEWED_AT) ?: createdAt,
                isDeleted = false,
                syncStatus = SyncStatus.SYNCED,
            )
            upserts.add(json.encodeToJsonElement(entry))
        }

        DeltaSyncResponse(
            items = if (upserts.isEmpty()) emptyMap() else mapOf(ENTITY_HISTORY to upserts),
            deletedIds = if (deletes.isEmpty()) emptyMap() else mapOf(ENTITY_HISTORY to deletes),
            serverTime = serverTime,
            hasMore = false,
        )
    }

    private companion object {
        const val ENTITY_HISTORY = "history"
        const val ANALYSES_COLLECTION = "analyses"
        const val USERS_COLLECTION = "users"
        const val HISTORY_SUBCOLLECTION = "history"

        const val FIELD_ID = "id"
        const val FIELD_URL_HASH = "urlHash"
        const val FIELD_LANG = "lang"
        const val FIELD_TITLE = "title"
        const val FIELD_SOURCE_NAME = "sourceName"
        const val FIELD_CANONICAL_URL = "canonicalUrl"
        const val FIELD_PAYLOAD_JSON = "payloadJson"
        const val FIELD_MODEL = "model"
        const val FIELD_PROMPT_VERSION = "promptVersion"
        const val FIELD_HIT_COUNT = "hitCount"
        const val FIELD_UPDATED_AT = "updatedAt"

        const val FIELD_ACCOUNT_ID = "accountId"
        const val FIELD_ANALYSIS_ID = "analysisId"
        const val FIELD_IS_BOOKMARKED = "isBookmarked"
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_LAST_VIEWED_AT = "lastViewedAt"
        const val FIELD_IS_DELETED = "isDeleted"
    }
}

actual fun getAnalysisRemoteDataSource() = module {
    single<AnalysisRemoteDataSource> { AnalysisRemoteDataSourceImpl(appRemoteConfig = get()) }
}
