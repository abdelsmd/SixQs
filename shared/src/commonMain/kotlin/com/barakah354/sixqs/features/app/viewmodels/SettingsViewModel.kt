package com.barakah354.sixqs.features.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.common.exceptions.toUiError
import com.barakah354.sixqs.data.config.AppRemoteConfig
import com.barakah354.sixqs.data.config.DefaultAppRemoteConfig
import com.barakah354.sixqs.data.config.RemoteConfigDefaults
import com.barakah354.sixqs.data.preferences.AppPrefDataSource
import com.barakah354.sixqs.domain.UiEvent
import com.barakah354.sixqs.features.analysis.data.sources.remote.AnalysisAiDataSource
import com.barakah354.sixqs.features.auth.data.AuthRepository
import com.barakah354.sixqs.features.auth.data.enums.ThemePreference
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val credits: Int = RemoteConfigDefaults.INITIAL_FREE_CREDITS,
    val privacyPolicyUrl: String = RemoteConfigDefaults.PRIVACY_POLICY_URL,
    val termsOfUseUrl: String = RemoteConfigDefaults.TERMS_OF_USE_URL,
    val isOnDeviceAiAvailable: Boolean = false,
    val isOnDeviceAiEnabled: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isDeletingAccount: Boolean = false,
)

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val appPrefDataSource: AppPrefDataSource,
    private val analysisAiDataSource: AnalysisAiDataSource,
    appRemoteConfig: AppRemoteConfig = DefaultAppRemoteConfig(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            credits = appRemoteConfig.initialFreeCredits,
            privacyPolicyUrl = appRemoteConfig.privacyPolicyUrl,
            termsOfUseUrl = appRemoteConfig.termsOfUseUrl,
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent<Unit>>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val available = runCatching { analysisAiDataSource.isOnDeviceAvailable() }.getOrDefault(false)
            val enabled = available && appPrefDataSource.isOnDeviceAiEnabled()
            _uiState.update {
                it.copy(
                    isOnDeviceAiAvailable = available,
                    isOnDeviceAiEnabled = enabled,
                )
            }
        }
        viewModelScope.launch {
            authRepository.observeCurrentAccount().collect { account ->
                if (account != null) {
                    _uiState.update { it.copy(credits = account.credits) }
                }
            }
        }
    }

    fun updateOnDeviceAiEnabled(enabled: Boolean) {
        if (!_uiState.value.isOnDeviceAiAvailable) return
        appPrefDataSource.setOnDeviceAiEnabled(enabled)
        _uiState.update { it.copy(isOnDeviceAiEnabled = enabled) }
    }

    fun updateThemePreference(isDark: Boolean) {
        viewModelScope.launch {
            val pref = if (isDark) ThemePreference.DARK else ThemePreference.LIGHT
            authRepository.updateThemePreference(pref)
        }
    }

    fun logout() {
        if (_uiState.value.isLoggingOut || _uiState.value.isDeletingAccount) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            authRepository.logout()
                .onSuccess {
                    _uiState.update { it.copy(isLoggingOut = false) }
                    _events.send(UiEvent.Success(Unit))
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(isLoggingOut = false) }
                    _events.send(UiEvent.Error(throwable.toUiError()))
                }
        }
    }

    fun deleteAccount(currentPassword: String? = null) {
        if (_uiState.value.isLoggingOut || _uiState.value.isDeletingAccount) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingAccount = true) }
            authRepository.deleteAccount(currentPassword?.takeIf { it.isNotBlank() })
                .onSuccess {
                    _uiState.update { it.copy(isDeletingAccount = false) }
                    _events.send(UiEvent.Success(Unit))
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(isDeletingAccount = false) }
                    _events.send(UiEvent.Error(throwable.toUiError()))
                }
        }
    }
}
