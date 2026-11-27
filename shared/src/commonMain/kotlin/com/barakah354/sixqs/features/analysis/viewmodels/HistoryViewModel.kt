package com.barakah354.sixqs.features.analysis.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.features.analysis.data.AnalysisRepository
import com.barakah354.sixqs.features.analysis.data.relationships.HistoryWithAnalysis
import com.barakah354.sixqs.utils.SyncStatus
import com.barakah354.sixqs.utils.Synced
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val analysisRepository: AnalysisRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val refreshTrigger = MutableStateFlow(false)

    val syncedHistory: StateFlow<Synced<List<HistoryWithAnalysis>>> = refreshTrigger
        .flatMapLatest { force ->
            analysisRepository.observeSyncedHistory(force = force)
        }
        .combine(_searchQuery) { synced, query ->
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                synced
            } else {
                val filtered = synced.data.filter { item ->
                    val a = item.analysis.analysis
                    a.title.contains(trimmed, ignoreCase = true) ||
                        a.sourceName.contains(trimmed, ignoreCase = true) ||
                        a.oneLineSummary.contains(trimmed, ignoreCase = true)
                }
                synced.copy(data = filtered)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = Synced(emptyList(), SyncStatus.Syncing),
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun refresh() {
        refreshTrigger.value = true
    }

    fun deleteHistoryItem(historyId: String) {
        viewModelScope.launch {
            analysisRepository.deleteHistoryItem(historyId)
        }
    }
}
