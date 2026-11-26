package com.barakah354.sixqs.features.analysis.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barakah354.sixqs.common.exceptions.UiError
import com.barakah354.sixqs.common.exceptions.toUiError
import com.barakah354.sixqs.domain.UiState
import com.barakah354.sixqs.features.analysis.data.AnalysisRepository
import com.barakah354.sixqs.features.analysis.data.relationships.AnalysisWithDetails
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AnalysisViewModel(
    private val analysisRepository: AnalysisRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<AnalysisWithDetails>>(UiState.Loading)
    val uiState: StateFlow<UiState<AnalysisWithDetails>> = _uiState.asStateFlow()

    private var activeUrl: String? = null
    private var activeAnalysisId: String? = null
    private var hasInitialized = false
    private var analysisJob: Job? = null

    fun startAnalysis(url: String?, analysisId: String?) {
        if (hasInitialized && activeUrl == url && activeAnalysisId == analysisId) return
        hasInitialized = true
        activeUrl = url
        activeAnalysisId = analysisId
        runAnalysis(url = url, analysisId = analysisId)
    }

    fun retry() {
        runAnalysis(url = activeUrl, analysisId = activeAnalysisId)
    }

    private fun runAnalysis(url: String?, analysisId: String?) {
        analysisJob?.cancel()
        _uiState.value = UiState.Loading

        analysisJob = viewModelScope.launch {
            when {
                !analysisId.isNullOrBlank() -> {
                    val cached = analysisRepository.getAnalysisById(analysisId)
                    if (cached != null) {
                        _uiState.value = UiState.Success(cached)
                    } else if (!url.isNullOrBlank()) {
                        analyzeUrl(url)
                    } else {
                        _uiState.value = UiState.Error(UiError.NotFound)
                    }
                }

                !url.isNullOrBlank() -> {
                    analyzeUrl(url)
                }

                else -> {
                    _uiState.value = UiState.Error(UiError.BadRequest)
                }
            }
        }
    }

    private suspend fun analyzeUrl(url: String) {
        analysisRepository.analyzeUrl(rawUrl = url)
            .onSuccess { analysis ->
                _uiState.value = UiState.Success(analysis)
            }
            .onFailure { throwable ->
                _uiState.value = UiState.Error(throwable.toUiError())
            }
    }
}
