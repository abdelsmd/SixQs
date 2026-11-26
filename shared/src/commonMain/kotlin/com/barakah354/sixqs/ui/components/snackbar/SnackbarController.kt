package com.barakah354.sixqs.ui.components.snackbar

import androidx.compose.runtime.staticCompositionLocalOf

interface SnackbarController {
    fun show(success: Boolean, message: String, actionLabel: String? = null)
}

// Provider
val LocalSnackbarController = staticCompositionLocalOf<SnackbarController> {
    error("SnackbarController not provided! Make sure CompositionLocalProvider is set up.")
}