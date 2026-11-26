package com.barakah354.sixqs.utils

import com.barakah354.sixqs.data.DeltaSyncResponse
import com.barakah354.sixqs.data.preferences.AppPrefDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonElement
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.flow as flowBuilder

/** Outcome of the remote sync, delivered next to the local data (never instead of it). */
sealed interface SyncStatus {
    data object Syncing : SyncStatus
    data object Idle : SyncStatus
    data class Failed(val error: Throwable) : SyncStatus
}

/** Local data (always present) + the state of the remote sync that runs alongside it. */
data class Synced<out R>(val data: R, val status: SyncStatus) {
    val syncError: Throwable? get() = (status as? SyncStatus.Failed)?.error
}

/**
 * A generic wrapper for repository fetch operations.
 * Local DB is the source of truth: data is always emitted from the local DB, while the remote
 * delta sync runs concurrently and reports its state through [SyncStatus].
 *
 * @property appPrefDataSource Data source for managing sync timestamps.
 * @property externalScope A long-lived scope so synchronization completes even if the triggering
 * flow is canceled. It should use a SupervisorJob.
 */
class SyncCallWrapper(
    private val externalScope: CoroutineScope,
    private val appPrefDataSource: AppPrefDataSource,
) {
    companion object {
        const val TTL_SHORT = 30_000L      // 30 seconds
        const val TTL_MEDIUM = 300_000L    // 5 minutes
        const val TTL_LONG = 1_800_000L    // 30 minutes

        /** Hard stop so a misbehaving server can't make us loop forever. */
        private const val MAX_PAGES = 500

        /** Safety buffer to account for server commit latency or clock skew at timestamp boundary. */
        private const val CLOCK_SKEW_SAFETY_BUFFER_MS = 1_000L

        /** Maximum in-memory entries for sync marks and cached mutexes to avoid unbounded memory growth. */
        private const val MAX_CACHE_ENTRIES = 300

        /** Maximum consecutive empty pages before gracefully stopping pagination. */
        private const val MAX_CONSECUTIVE_EMPTY_PAGES = 5
    }

    private val lastSyncMarks = LinkedHashMap<String, TimeMark>()
    private val syncMutexes = mutableMapOf<String, Mutex>()
    private val inFlightSyncs = mutableMapOf<String, Deferred<SyncStatus>>()
    private val mapMutex = Mutex()

    // ----------------------------- Sync

    /**
     * Wraps a call that returns a [Flow].
     *
     * Emits local data immediately (it never waits for the network). The remote sync runs
     * concurrently in [externalScope]; its state is combined into every emission as [SyncStatus].
     * A sync failure never terminates or poisons the flow: it arrives as [SyncStatus.Failed]
     * together with the (possibly stale) local data.
     */
    fun <R> flow(
        syncKey: String,
        ttl: Long = 30_000L,
        force: Boolean = false,
        fetchRemote: suspend (lastSync: Long, page: Int) -> DeltaSyncResponse,
        saveLocal: suspend (Map<String, List<JsonElement>>) -> Unit,
        deleteLocal: suspend (Map<String, List<String>>) -> Unit,
        getLocal: () -> Flow<R>
    ): Flow<Synced<R>> = flowBuilder {
        val fresh = isFresh(syncKey, ttl, force)
        val inFlight = hasInFlight(syncKey)
        val status = MutableStateFlow(
            if (fresh && !inFlight) SyncStatus.Idle else SyncStatus.Syncing
        )

        if (!fresh || inFlight) {
            // externalScope: survives collector cancellation (e.g. rotation, quick navigation).
            // runOrJoinSync deduplicates with any existing in-flight job for syncKey.
            externalScope.launch {
                try {
                    status.value = runOrJoinSync(syncKey, ttl, force, fetchRemote, saveLocal, deleteLocal)
                } catch (_: CancellationException) {
                    status.value = SyncStatus.Idle
                }
            }
        }

        emitAll(getLocal().combine(status) { data, s -> Synced(data, s) })
    }

    fun <R> flow(
        syncKey: String,
        ttl: Long = 30_000L,
        force: Boolean = false,
        fetchRemote: suspend (lastSync: Long) -> DeltaSyncResponse,
        saveLocal: suspend (Map<String, List<JsonElement>>) -> Unit,
        deleteLocal: suspend (Map<String, List<String>>) -> Unit,
        getLocal: () -> Flow<R>
    ): Flow<Synced<R>> = flow(
        syncKey = syncKey,
        ttl = ttl,
        force = force,
        fetchRemote = { lastSync, _ -> fetchRemote(lastSync).copy(hasMore = false) },
        saveLocal = saveLocal,
        deleteLocal = deleteLocal,
        getLocal = getLocal
    )

    /**
     * Wraps a suspend call that returns a single data object or list.
     * Syncs first (sequentially), then reads local data. If the sync fails, local data is still
     * returned and the failure is reported in [Synced.status] instead of being thrown.
     */
    suspend fun <R> data(
        syncKey: String,
        ttl: Long = 30_000L,
        force: Boolean = false,
        fetchRemote: suspend (lastSync: Long, page: Int) -> DeltaSyncResponse,
        saveLocal: suspend (Map<String, List<JsonElement>>) -> Unit,
        deleteLocal: suspend (Map<String, List<String>>) -> Unit,
        getLocal: suspend () -> R
    ): Synced<R> {
        val status = runOrJoinSync(syncKey, ttl, force, fetchRemote, saveLocal, deleteLocal)
        return Synced(getLocal(), status)
    }

    suspend fun <R> data(
        syncKey: String,
        ttl: Long = 30_000L,
        force: Boolean = false,
        fetchRemote: suspend (lastSync: Long) -> DeltaSyncResponse,
        saveLocal: suspend (Map<String, List<JsonElement>>) -> Unit,
        deleteLocal: suspend (Map<String, List<String>>) -> Unit,
        getLocal: suspend () -> R
    ): Synced<R> = data(
        syncKey = syncKey,
        ttl = ttl,
        force = force,
        fetchRemote = { lastSync, _ -> fetchRemote(lastSync).copy(hasMore = false) },
        saveLocal = saveLocal,
        deleteLocal = deleteLocal,
        getLocal = getLocal
    )

    /**
     * Performs the delta sync. Throws on failure; the watermark only advances after every page
     * succeeded, so a failed sync is simply retried from the same point (upserts are idempotent).
     */
    suspend fun sync(
        syncKey: String,
        ttl: Long,
        force: Boolean = false,
        fetchRemote: suspend (lastSync: Long, page: Int) -> DeltaSyncResponse,
        saveLocal: suspend (Map<String, List<JsonElement>>) -> Unit,
        deleteLocal: suspend (Map<String, List<String>>) -> Unit
    ) {
        getSyncMutex(syncKey).withLock {
            // Re-check inside the lock: a concurrent caller may have just finished syncing.
            if (isFresh(syncKey, ttl, force)) return@withLock

            val lastSync = appPrefDataSource.getLastSyncTimestamp(syncKey).coerceAtLeast(0L)
            val queryTimestamp = if (lastSync > 0L) maxOf(0L, lastSync - CLOCK_SKEW_SAFETY_BUFFER_MS) else 0L

            val accumulatedItems = mutableMapOf<String, MutableList<JsonElement>>()
            val accumulatedDeletes = mutableMapOf<String, MutableList<String>>()

            var currentPage = 0
            var hasMore = true
            var initialServerTime: Long? = null
            var consecutiveEmptyPages = 0

            while (hasMore) {
                check(currentPage < MAX_PAGES) { "Sync '$syncKey' exceeded $MAX_PAGES pages" }

                val response = fetchRemote(queryTimestamp, currentPage)

                if (initialServerTime == null) {
                    initialServerTime = response.serverTime
                }

                val hasItems = response.items.any { it.value.isNotEmpty() }
                val hasDeletes = response.deletedIds.any { it.value.isNotEmpty() }

                if (hasItems) {
                    response.items.forEach { (entity, items) ->
                        if (items.isNotEmpty()) {
                            accumulatedItems.getOrPut(entity) { mutableListOf() }.addAll(items)
                        }
                    }
                }

                if (hasDeletes) {
                    response.deletedIds.forEach { (entity, ids) ->
                        if (ids.isNotEmpty()) {
                            accumulatedDeletes.getOrPut(entity) { mutableListOf() }.addAll(ids)
                        }
                    }
                }

                // If page has neither items nor deletes, gracefully prevent spinning on server filter anomalies
                if (!hasItems && !hasDeletes) {
                    consecutiveEmptyPages++
                    if (consecutiveEmptyPages >= MAX_CONSECUTIVE_EMPTY_PAGES) {
                        break
                    }
                } else {
                    consecutiveEmptyPages = 0
                }

                hasMore = response.hasMore
                currentPage++
            }

            // Ensure coroutine was not canceled before writing to local DB (e.g. session logout)
            currentCoroutineContext().ensureActive()

            // Delete obsolete IDs first, then upsert new/updated data
            if (accumulatedDeletes.isNotEmpty()) deleteLocal(accumulatedDeletes)
            if (accumulatedItems.isNotEmpty()) saveLocal(accumulatedItems)

            // Anchor watermark to the initial page's server time to avoid clock drift across pages
            val finalWatermark = initialServerTime ?: lastSync
            appPrefDataSource.setLastSyncTimestamp(syncKey, maxOf(lastSync, finalWatermark))

            recordSyncCompletion(syncKey)
        }
    }

    // ----------------------------- Actions

    suspend fun clearSyncMarks() {
        mapMutex.withLock {
            lastSyncMarks.clear()
            syncMutexes.clear()
            inFlightSyncs.values.forEach { it.cancel() }
            inFlightSyncs.clear()
        }
    }

    // ----------------------------- Helpers

    private suspend fun getSyncMutex(key: String): Mutex = mapMutex.withLock {
        val mutex = syncMutexes.getOrPut(key) { Mutex() }
        trimCacheIfNeeded()
        mutex
    }

    private suspend fun isFresh(syncKey: String, ttl: Long, force: Boolean): Boolean {
        if (force) return false
        val mark = mapMutex.withLock { lastSyncMarks[syncKey] } ?: return false
        return mark.elapsedNow() < ttl.milliseconds
    }

    private suspend fun hasInFlight(syncKey: String): Boolean = mapMutex.withLock {
        inFlightSyncs[syncKey]?.isActive == true
    }

    private suspend fun recordSyncCompletion(syncKey: String) = mapMutex.withLock {
        lastSyncMarks[syncKey] = TimeSource.Monotonic.markNow()
        trimCacheIfNeeded()
    }

    private fun trimCacheIfNeeded() {
        while (syncMutexes.size > MAX_CACHE_ENTRIES) {
            val keyToRemove = syncMutexes.keys.firstOrNull { key ->
                val m = syncMutexes[key]
                m != null && !m.isLocked && (inFlightSyncs[key]?.isActive != true)
            } ?: break
            syncMutexes.remove(keyToRemove)
        }
        while (lastSyncMarks.size > MAX_CACHE_ENTRIES) {
            val oldestKey = lastSyncMarks.keys.firstOrNull() ?: break
            lastSyncMarks.remove(oldestKey)
        }
    }

    /**
     * Executes or joins an in-flight sync operation for the given [syncKey].
     * If a sync for [syncKey] is already active and [force] is false, new callers await that existing job.
     */
    private suspend fun runOrJoinSync(
        syncKey: String,
        ttl: Long,
        force: Boolean,
        fetchRemote: suspend (lastSync: Long, page: Int) -> DeltaSyncResponse,
        saveLocal: suspend (Map<String, List<JsonElement>>) -> Unit,
        deleteLocal: suspend (Map<String, List<String>>) -> Unit
    ): SyncStatus {
        val deferred: Deferred<SyncStatus> = mapMutex.withLock {
            val existing = inFlightSyncs[syncKey]
            if (existing != null && existing.isActive && !force) {
                existing
            } else {
                lateinit var self: Deferred<SyncStatus>
                self = externalScope.async {
                    try {
                        runSync(syncKey, ttl, force, fetchRemote, saveLocal, deleteLocal)
                    } finally {
                        mapMutex.withLock {
                            // Check reference equality directly (avoids the Completing vs Completed coroutine state trap)
                            if (inFlightSyncs[syncKey] === self) {
                                inFlightSyncs.remove(syncKey)?.let { }
                            }
                        }
                    }
                }
                inFlightSyncs[syncKey] = self
                self
            }
        }

        return try {
            deferred.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SyncStatus.Failed(e)
        }
    }

    /** Runs [sync] and converts any failure into a [SyncStatus]. Never throws (except cancellation). */
    private suspend fun runSync(
        syncKey: String,
        ttl: Long,
        force: Boolean,
        fetchRemote: suspend (lastSync: Long, page: Int) -> DeltaSyncResponse,
        saveLocal: suspend (Map<String, List<JsonElement>>) -> Unit,
        deleteLocal: suspend (Map<String, List<String>>) -> Unit
    ): SyncStatus = try {
        sync(syncKey, ttl, force, fetchRemote, saveLocal, deleteLocal)
        SyncStatus.Idle
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        SyncStatus.Failed(e)
    }
}