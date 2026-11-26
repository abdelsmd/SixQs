package com.barakah354.sixqs.features.auth.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.common.exceptions.UiError
import com.barakah354.sixqs.common.exceptions.toUiError
import com.barakah354.sixqs.domain.UiEvent
import com.barakah354.sixqs.features.auth.data.AuthRepository
import com.barakah354.sixqs.features.auth.data.entities.Account
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
)

class RegisterViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent<Account>>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onDisplayNameChange(displayName: String) {
        _uiState.update { it.copy(displayName = displayName) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword) }
    }

    fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        viewModelScope.launch {
            if (state.password != state.confirmPassword) {
                _events.send(
                    UiEvent.Error(UiError.Validation(mapOf("confirmPassword" to "Passwords do not match")))
                )
                return@launch
            }

            _uiState.update { it.copy(isLoading = true) }
            authRepository.signUpWithEmail(
                email = state.email,
                password = state.password,
                displayName = state.displayName.takeIf { it.isNotBlank() },
            ).onSuccess { account ->
                _uiState.update { it.copy(isLoading = false) }
                _events.send(UiEvent.Success(account))
            }.onFailure { throwable ->
                _uiState.update { it.copy(isLoading = false) }
                _events.send(UiEvent.Error(throwable.toUiError()))
            }
        }
    }
}
