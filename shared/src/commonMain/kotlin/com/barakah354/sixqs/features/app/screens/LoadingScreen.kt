package com.barakah354.sixqs.features.app.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.barakah354.sixqs.features.analysis.screens.AmbientGlowBackground
import com.barakah354.sixqs.features.app.viewmodels.LoadingViewModel
import com.barakah354.sixqs.ui.theme.SixQsTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.brand_short

@Composable
internal fun LoadingRoute(
    onNavigateToAuth: () -> Unit,
    onNavigateToMain: () -> Unit,
    viewModel: LoadingViewModel = koinViewModel(),
) {
    LaunchedEffect(viewModel) {
        viewModel.isAuthenticated.collect { isLoggedIn ->
            if (isLoggedIn) {
                onNavigateToMain()
            } else {
                onNavigateToAuth()
            }
        }
    }

    LoadingScreen()
}

@Composable
fun LoadingScreen() {
    AmbientGlowBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.brand_short),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 48.sp,
                    letterSpacing = (-1.5).sp,
                ),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview
@Composable
private fun LoadingScreenDarkPreview() {
    SixQsTheme(darkTheme = true) {
        LoadingScreen()
    }
}

@Preview
@Composable
private fun LoadingScreenLightPreview() {
    SixQsTheme(darkTheme = false) {
        LoadingScreen()
    }
}
