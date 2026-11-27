package com.barakah354.sixqs.features.analysis.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.data.config.AppRemoteConfig
import com.barakah354.sixqs.data.config.DefaultAppRemoteConfig
import com.barakah354.sixqs.features.analysis.data.AnalysisRepository
import com.barakah354.sixqs.features.analysis.data.relationships.AnalysisWithDetails
import com.barakah354.sixqs.features.analysis.data.utils.UrlNormalizer
import com.barakah354.sixqs.utils.system.SharedUrlHolder
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    analysisRepository: AnalysisRepository,
    private val sharedUrlHolder: SharedUrlHolder,
    private val appRemoteConfig: AppRemoteConfig = DefaultAppRemoteConfig(),
) : ViewModel() {

    val latestAnalysis: StateFlow<AnalysisWithDetails?> = analysisRepository.observeSyncedHistory()
        .map { synced -> synced.data.firstOrNull()?.analysis }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null,
        )

    val pendingSharedUrl: StateFlow<String?> = sharedUrlHolder.pendingUrl

    fun consumeSharedUrl() {
        sharedUrlHolder.consume()
    }

    fun isAcceptedNewsUrl(url: String): Boolean =
        UrlNormalizer.isAcceptedNewsDomain(url, appRemoteConfig.acceptedNewsDomains)
}
