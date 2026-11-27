package com.barakah354.sixqs.features.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.features.auth.data.AuthRepository
import com.barakah354.sixqs.features.auth.utils.AuthEventBus
import com.barakah354.sixqs.features.auth.utils.SessionEndReason
import com.barakah354.sixqs.utils.SyncCallWrapper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi

class AppViewModel(
    private val authRepository: AuthRepository,
    private val authEventBus: AuthEventBus,
    private val syncCallWrapper: SyncCallWrapper,
) : ViewModel() {

    private val _preferredLanguageCode = MutableStateFlow(authRepository.getPreferredLanguage() ?: "en")
    val preferredLanguageCode: StateFlow<String> = _preferredLanguageCode.asStateFlow()

    // Events
    @OptIn(ExperimentalAtomicApi::class)
    private val isEndingSession = AtomicBoolean(false) // guards re-entrancy
    private val _navigateToAuth = MutableSharedFlow<SessionEndReason>(extraBufferCapacity = 1)
    val navigateToAuth = _navigateToAuth.asSharedFlow()

    init {
        viewModelScope.launch {
            authEventBus.sessionEndEvents.collect { reason ->
                endSession(reason)
            }
        }
    }

    @OptIn(ExperimentalAtomicApi::class)
    fun endSession(reason: SessionEndReason) {
        if (!isEndingSession.compareAndSet(expectedValue = false, newValue = true)) return
        viewModelScope.launch {
            try {
                syncCallWrapper.clearSyncMarks()
                _navigateToAuth.emit(reason)
            } finally {
                isEndingSession.exchange(false)
            }
        }
    }

    fun updateLanguage(languageCode: String) {
        _preferredLanguageCode.value = languageCode
        viewModelScope.launch {
            authRepository.updateLanguage(languageCode)
        }
    }

}
