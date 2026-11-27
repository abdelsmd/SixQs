package com.barakah354.sixqs.utils.system

import androidx.compose.runtime.Composable

/**
 * Returns a remembered helper `(String) -> Unit` that opens the platform share sheet
 * with the provided plain-text content.
 */
@Composable
expect fun rememberShareText(): (String) -> Unit
