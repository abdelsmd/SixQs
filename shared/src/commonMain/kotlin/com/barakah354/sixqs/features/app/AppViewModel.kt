package com.barakah354.sixqs.features.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.features.auth.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _preferredLanguageCode = MutableStateFlow(authRepository.getPreferredLanguage() ?: "fr")
    val preferredLanguageCode: StateFlow<String> = _preferredLanguageCode.asStateFlow()

    fun updateLanguage(languageCode: String) {
        _preferredLanguageCode.value = languageCode
        viewModelScope.launch {
            authRepository.updateLanguage(languageCode)
        }
    }

}