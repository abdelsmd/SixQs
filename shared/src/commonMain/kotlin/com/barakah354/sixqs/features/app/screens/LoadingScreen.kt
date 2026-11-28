package com.barakah354.sixqs.features.app.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.barakah354.sixqs.features.analysis.screens.AmbientGlowBackground
import com.barakah354.sixqs.features.app.AppViewModel
import com.barakah354.sixqs.ui.theme.SixQsTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.app_name
import sixqs.shared.generated.resources.logo
import sixqs.shared.generated.resources.scene_1
import sixqs.shared.generated.resources.scene_2
import sixqs.shared.generated.resources.scene_3
import sixqs.shared.generated.resources.scene_4
import sixqs.shared.generated.resources.scene_5
import sixqs.shared.generated.resources.scene_6
import sixqs.shared.generated.resources.scene_7
import kotlin.time.Duration.Companion.milliseconds

private const val SCENE_FRAME_DURATION_MS = 380L
private const val FAST_SCENE_FRAME_DURATION_MS = 200L
private const val LOGO_FINAL_HOLD_MS = 300L

@Composable
internal fun LoadingRoute(
    appViewModel: AppViewModel,
    onNavigateToAuth: () -> Unit,
    onNavigateToMain: () -> Unit,
) {
    val isLoggedIn by appViewModel.isLoggedIn.collectAsState()
    var isAnimationFinished by remember { mutableStateOf(false) }

    LaunchedEffect(isLoggedIn, isAnimationFinished) {
        if (!isAnimationFinished) return@LaunchedEffect
        when (isLoggedIn) {
            true -> onNavigateToMain()
            false -> onNavigateToAuth()
            null -> Unit
        }
    }

    LoadingScreen(
        onAnimationFinished = { isAnimationFinished = true }
    )
}

@Composable
fun LoadingScreen(
    onAnimationFinished: () -> Unit = {},
) {
    val frames = remember {
        listOf(
            Res.drawable.scene_1,
            Res.drawable.scene_2,
            Res.drawable.scene_3,
            Res.drawable.scene_4,
            Res.drawable.scene_5,
            Res.drawable.scene_6,
            Res.drawable.scene_7,
            Res.drawable.logo,
        )
    }
    var currentFrameIndex by remember { mutableIntStateOf(0) }
    val hapticFeedback = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        for (index in 1 until frames.size) {
            val frameDelay = if (index >= 6) FAST_SCENE_FRAME_DURATION_MS else SCENE_FRAME_DURATION_MS
            delay(frameDelay.milliseconds)
            currentFrameIndex = index
            val feedbackType = if (index == frames.lastIndex) {
                HapticFeedbackType.LongPress
            } else {
                HapticFeedbackType.TextHandleMove
            }
            hapticFeedback.performHapticFeedback(feedbackType)
        }
        delay(LOGO_FINAL_HOLD_MS.milliseconds)
        onAnimationFinished()
    }

    AmbientGlowBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = frames[currentFrameIndex],
                transitionSpec = {
                    val enterMs = if (currentFrameIndex >= 5) 160 else 280
                    val exitMs = if (currentFrameIndex >= 5) 130 else 220
                    (fadeIn(animationSpec = tween(durationMillis = enterMs)) +
                        scaleIn(initialScale = 0.94f, animationSpec = tween(durationMillis = enterMs))) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = exitMs))
                },
            ) { frameRes ->
                Image(
                    painter = painterResource(frameRes),
                    contentDescription = stringResource(Res.string.app_name),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(256.dp),
                )
            }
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
