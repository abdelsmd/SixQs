package com.barakah354.sixqs

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import com.barakah354.sixqs.features.app.AppViewModel
import com.barakah354.sixqs.navigation.NavigationRoot
import com.barakah354.sixqs.ui.components.snackbar.CustomSnackbar
import com.barakah354.sixqs.ui.components.snackbar.LocalSnackbarController
import com.barakah354.sixqs.ui.components.snackbar.SnackbarController
import com.barakah354.sixqs.ui.theme.SixQsTheme
import com.barakah354.sixqs.utils.languages.AppLanguage
import com.barakah354.sixqs.utils.languages.AppLanguageState
import com.barakah354.sixqs.utils.languages.LanguageManager
import com.barakah354.sixqs.utils.languages.LocalAppLanguageState
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
fun App(viewModel: AppViewModel = koinViewModel<AppViewModel>()) {
    // -------------------------------------------------- Declarations
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // ---------------------- Handle Multi-Language Support
    val preferredLanguageCode by viewModel.preferredLanguageCode.collectAsState()
    var currentLanguage by rememberSaveable { mutableStateOf(AppLanguage.fromCode(preferredLanguageCode)) }
    LaunchedEffect(preferredLanguageCode) {
        currentLanguage = AppLanguage.fromCode(preferredLanguageCode)
    }

    // ---------------------- Handle Theme
    val systemDark = isSystemInDarkTheme()
    var isDarkTheme by rememberSaveable { mutableStateOf(systemDark) }

    // ---------------------- Handle Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarSuccess by remember { mutableStateOf(false) }

    val snackbarController = remember {
        object : SnackbarController {
            override fun show(success: Boolean, message: String, actionLabel: String?) {
                if (snackbarHostState.currentSnackbarData != null) return
                snackbarSuccess = success
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = message,
                        actionLabel = actionLabel,
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    // -------------------------------------------------- UI
    CompositionLocalProvider(
        // Language
        LocalLayoutDirection provides currentLanguage.direction,
        LanguageManager provides currentLanguage,
        LocalAppLanguageState provides AppLanguageState(
            current = currentLanguage,
            update = {
                currentLanguage = it
                viewModel.updateLanguage(it.code)
            }
        ),
        // Snackbar
        LocalSnackbarController provides snackbarController
    ) {
        SixQsTheme(
            darkTheme = isDarkTheme,
            onToggleTheme = { isDarkTheme = !isDarkTheme }
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize().pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        snackbar = {
                            CustomSnackbar(
                                isSuccess = snackbarSuccess,
                                content = it.visuals.message
                            )
                        }
                    )
                }
            ) { _ ->
                NavigationRoot(
                    modifier = Modifier.fillMaxSize(),
                    appViewModel = viewModel,
                    onLoggedIn = { /*viewModel.loadSessionData()*/ }
                )
            }
        }

    }
}