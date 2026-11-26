package com.barakah354.sixqs.features.analysis.screens

import androidx.compose.runtime.Composable
import com.barakah354.sixqs.features.analysis.viewmodels.HomeViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun HomeRoute(
    goToAnalysis: (String) -> Unit,
    goToHistory: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    // -------------------------------------------------- Declarations
    // -------------------------------------------------- Side Effects
    // -------------------------------------------------- UI
    HomeScreen(
        goToAnalysis = goToAnalysis,
        goToHistory = goToHistory
    )
}

@Composable
fun HomeScreen(
    goToAnalysis: (String) -> Unit,
    goToHistory: () -> Unit,
) {
    // -------------------------------------------------- Declarations
    // -------------------------------------------------- UI
}