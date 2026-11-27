package com.barakah354.sixqs.navigation.subnavs

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.barakah354.sixqs.features.analysis.screens.AnalysisRoute
import com.barakah354.sixqs.features.analysis.screens.HistoryRoute
import com.barakah354.sixqs.features.analysis.screens.HomeRoute
import com.barakah354.sixqs.features.app.AppViewModel
import com.barakah354.sixqs.features.app.screens.SettingsRoute
import com.barakah354.sixqs.navigation.Route
import com.barakah354.sixqs.utils.languages.LanguageManager.currentLanguage
import com.barakah354.sixqs.utils.system.SharedUrlHolder
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.koin.compose.koinInject


// ------------------------------------ SERIALIZATION
private val NavigationSerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(Route.Main.Home::class, Route.Main.Home.serializer())
        subclass(Route.Main.Analysis::class, Route.Main.Analysis.serializer())
        subclass(Route.Main.History::class, Route.Main.History.serializer())
        subclass(Route.Main.Settings::class, Route.Main.Settings.serializer())
    }
}

// ------------------------------------ NAVIGATION
@Composable
fun MainNavigation(
    modifier: Modifier = Modifier,
    onNavigationActivated: () -> Unit,
    onLoggedOut: () -> Unit,
    appViewModel: AppViewModel
) {
    // -------------------------------------------------- Declarations
    val activeBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration { serializersModule = NavigationSerializersModule },
        Route.Main.Home
    )
    val sharedUrlHolder: SharedUrlHolder = koinInject()
    val pendingSharedUrl by sharedUrlHolder.pendingUrl.collectAsState()

    // -------------------------------------------------- Side Effects
    LaunchedEffect(Unit) {
        onNavigationActivated()
        appViewModel.navigateToAuth.collect { onLoggedOut() }
    }

    LaunchedEffect(pendingSharedUrl) {
        if (!pendingSharedUrl.isNullOrBlank()) {
            while (activeBackStack.size > 1) {
                activeBackStack.removeLastOrNull()
            }
        }
    }

    // -------------------------------------------------- UI
    Column(Modifier.fillMaxSize()) {
        key(currentLanguage) {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                ) { innerPadding ->
                    NavDisplay(
                        modifier = modifier.padding(innerPadding),
                        backStack = activeBackStack,
                        onBack = { if (activeBackStack.size > 1) activeBackStack.removeLastOrNull() },
                        transitionSpec = { ContentTransform(EnterTransition.None, ExitTransition.None) },
                        popTransitionSpec = { ContentTransform(EnterTransition.None, ExitTransition.None) },
                        predictivePopTransitionSpec = { ContentTransform(EnterTransition.None, ExitTransition.None) },
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator()
                        ),
                        entryProvider = entryProvider {
                            entry<Route.Main.Home> {
                                HomeRoute(
                                    goToHistory = { activeBackStack.add(Route.Main.History) },
                                    goToAnalysis = { url -> activeBackStack.add(Route.Main.Analysis(url = url)) },
                                    goToLatestAnalysis = { analysisId ->
                                        activeBackStack.add(Route.Main.Analysis(analysisId = analysisId))
                                    },
                                    goToSettings = { activeBackStack.add(Route.Main.Settings) },
                                )
                            }

                            entry<Route.Main.Settings> {
                                SettingsRoute(
                                    onBackClick = {
                                        if (activeBackStack.size > 1) activeBackStack.removeLastOrNull()
                                    }
                                )
                            }

                            entry<Route.Main.Analysis> { key ->
                                AnalysisRoute(
                                    url = key.url,
                                    analysisId = key.analysisId,
                                    onBackClick = {
                                        if (activeBackStack.size > 1) activeBackStack.removeLastOrNull()
                                    }
                                )
                            }

                            entry<Route.Main.History> {
                                HistoryRoute(
                                    onBackClick = {
                                        if (activeBackStack.size > 1) activeBackStack.removeLastOrNull()
                                    },
                                    onItemClick = { analysisId ->
                                        activeBackStack.add(Route.Main.Analysis(analysisId = analysisId))
                                    }
                                )
                            }
                        }
                    )

                }
            }
        }
    }
}