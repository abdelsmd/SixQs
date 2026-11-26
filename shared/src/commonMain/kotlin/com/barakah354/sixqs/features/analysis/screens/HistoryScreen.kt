package com.barakah354.sixqs.features.analysis.screens

import androidx.compose.runtime.Composable
import com.barakah354.sixqs.features.analysis.viewmodels.HistoryViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun HistoryRoute(
    onBackClick: () -> Unit,
    viewModel: HistoryViewModel = koinViewModel()
) {
    // -------------------------------------------------- Declarations
    // -------------------------------------------------- Side Effects
    // -------------------------------------------------- UI
    HistoryScreen(onBackClick = onBackClick)
}

@Composable
fun HistoryScreen(onBackClick: () -> Unit) {
    // -------------------------------------------------- Declarations
    // -------------------------------------------------- UI
}