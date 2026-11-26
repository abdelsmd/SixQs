package com.barakah354.sixqs.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * A full-screen helper container designed for testing and previewing UI components.
 *
 * Provides a clean background, [MaterialTheme] wrapping, optional title header,
 * and vertical scrolling layout so components can be viewed in screen context.
 *
 * @param modifier Modifier applied to the root container.
 * @param backgroundColor Background color of the screen. Defaults to MaterialTheme colorScheme background.
 * @param isScrollable Whether the screen content should be vertically scrollable.
 * @param horizontalAlignment Horizontal alignment for child components.
 * @param verticalArrangement Vertical spacing/arrangement between components.
 * @param contentPadding Padding applied around the screen content.
 * @param content The UI component(s) to render within the screen.
 */
@Composable
fun ComponentPreviewScreen(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    isScrollable: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    contentPadding: PaddingValues = PaddingValues(24.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    MaterialTheme {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = backgroundColor,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .let { if (isScrollable) it.verticalScroll(rememberScrollState()) else it }
                    .padding(contentPadding),
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = verticalArrangement,
            ) {
                content()
            }
        }
    }
}

@Preview
@Composable
private fun ComponentPreviewScreenPreview() {
    ComponentPreviewScreen {
        // TEST ELEMENTS HERE...
    }
}