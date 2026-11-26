package com.barakah354.sixqs.features.auth.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.common.exceptions.toUiError
import com.barakah354.sixqs.domain.UiEvent
import com.barakah354.sixqs.features.auth.data.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val isEmailSent: Boolean = false,
)

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent<Unit>>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, isEmailSent = false) }
    }

    fun sendResetLink() {
        val state = _uiState.value
        if (state.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.sendPasswordResetEmail(state.email)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isEmailSent = true) }
                    _events.send(UiEvent.Success(Unit))
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(UiEvent.Error(throwable.toUiError()))
                }
        }
    }
}
