package com.barakah354.sixqs.ui.components.snackbar

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun CustomSnackbar(content: String, isSuccess: Boolean = false) {
    Snackbar(
        modifier = Modifier.padding(16.dp),
        containerColor = if (isSuccess) MaterialTheme.colorScheme.surfaceVariant
        else MaterialTheme.colorScheme.errorContainer
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = content,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (isSuccess) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onErrorContainer
            ),
            textAlign = TextAlign.Center
        )
    }
}