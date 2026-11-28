package com.barakah354.sixqs.features.analysis.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.data.config.AppRemoteConfig
import com.barakah354.sixqs.data.config.DefaultAppRemoteConfig
import com.barakah354.sixqs.features.analysis.data.AnalysisRepository
import com.barakah354.sixqs.features.analysis.data.relationships.AnalysisWithDetails
import com.barakah354.sixqs.features.analysis.data.utils.UrlNormalizer
import com.barakah354.sixqs.features.auth.data.AuthRepository
import com.barakah354.sixqs.utils.system.SharedUrlHolder
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    analysisRepository: AnalysisRepository,
    private val authRepository: AuthRepository,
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

    private val _isEmailVerified = MutableStateFlow(true)
    val isEmailVerified: StateFlow<Boolean> = _isEmailVerified.asStateFlow()

    private val _isSendingVerification = MutableStateFlow(false)
    val isSendingVerification: StateFlow<Boolean> = _isSendingVerification.asStateFlow()

    private val _verificationEvents = Channel<Boolean>(Channel.BUFFERED)
    val verificationEvents = _verificationEvents.receiveAsFlow()

    init {
        refreshEmailVerification()
    }

    fun refreshEmailVerification() {
        viewModelScope.launch {
            authRepository.isEmailVerified()
                .onSuccess { verified -> _isEmailVerified.value = verified }
        }
    }

    fun sendVerificationEmail() {
        if (_isSendingVerification.value) return
        viewModelScope.launch {
            _isSendingVerification.value = true
            authRepository.sendEmailVerification()
                .onSuccess { _verificationEvents.send(true) }
                .onFailure { _verificationEvents.send(false) }
            _isSendingVerification.value = false
        }
    }

    fun consumeSharedUrl() {
        sharedUrlHolder.consume()
    }

    fun isAcceptedNewsUrl(url: String): Boolean =
        UrlNormalizer.isAcceptedNewsDomain(url, appRemoteConfig.acceptedNewsDomains)
}
