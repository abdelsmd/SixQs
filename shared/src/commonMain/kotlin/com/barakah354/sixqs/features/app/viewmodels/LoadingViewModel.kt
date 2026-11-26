package com.barakah354.sixqs.features.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.features.auth.data.AuthRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class LoadingViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _isAuthenticated = Channel<Boolean>(Channel.CONFLATED)
    val isAuthenticated = _isAuthenticated.receiveAsFlow()

    init {
        checkAuthAndProceed()
    }

    private fun checkAuthAndProceed() {
        viewModelScope.launch {
            val authDeferred = async { authRepository.isLoggedIn() }
            delay(SPLASH_DELAY_MS.milliseconds)
            val loggedIn = authDeferred.await()
            _isAuthenticated.send(loggedIn)
        }
    }

    private companion object {
        const val SPLASH_DELAY_MS = 2_000L
    }
}
