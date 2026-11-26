package com.barakah354.sixqs.features.analysis.screens

import androidx.compose.runtime.Composable
import com.barakah354.sixqs.features.analysis.viewmodels.AnalysisViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun AnalysisRoute(
    onBackClick: () -> Unit,
    viewModel: AnalysisViewModel = koinViewModel()
) {
    // -------------------------------------------------- Declarations
    // -------------------------------------------------- Side Effects
    // -------------------------------------------------- UI
    AnalysisScreen(onBackClick = onBackClick)
}

@Composable
fun AnalysisScreen(onBackClick: () -> Unit) {
    // -------------------------------------------------- Declarations
    // -------------------------------------------------- UI
}