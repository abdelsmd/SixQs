package com.barakah354.sixqs.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.barakah354.sixqs.features.app.AppViewModel
import com.barakah354.sixqs.features.app.screens.LoadingRoute
import com.barakah354.sixqs.navigation.subnavs.AuthNavigation
import com.barakah354.sixqs.navigation.subnavs.MainNavigation
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier,
    onLoggedIn: (Boolean) -> Unit,
    appViewModel: AppViewModel
) {

    // -------------------------------------------------- Define BackStack
    val rootBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Route.Loading::class, Route.Loading.serializer())
                    subclass(Route.Auth::class, Route.Auth.serializer())
                    subclass(Route.Main::class, Route.Main.serializer())
                }
            }
        },
        Route.Loading
    )

    // -------------------------------------------------- UI
    NavDisplay(
        modifier = modifier,
        backStack = rootBackStack,
        transitionSpec = { ContentTransform(EnterTransition.None, ExitTransition.None) },
        popTransitionSpec = { ContentTransform(EnterTransition.None, ExitTransition.None) },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Route.Loading> {
                LoadingRoute(
                    appViewModel = appViewModel,
                    onNavigateToAuth = {
                        rootBackStack.remove(Route.Loading)
                        if (rootBackStack.none { it is Route.Auth }) {
                            rootBackStack.add(Route.Auth)
                        }
                        onLoggedIn(false)
                    },
                    onNavigateToMain = {
                        rootBackStack.remove(Route.Loading)
                        if (rootBackStack.none { it is Route.Main }) {
                            rootBackStack.add(Route.Main)
                        }
                        onLoggedIn(true)
                    }
                )
            }

            entry<Route.Auth> {
                AuthNavigation(
                    onAuthenticated = {
                        rootBackStack.remove(Route.Auth)
                        if (rootBackStack.none { it is Route.Main }) {
                            rootBackStack.add(Route.Main)
                        }
                        onLoggedIn(true)
                    }
                )
            }

            entry<Route.Main> {
                MainNavigation(
                    appViewModel = appViewModel,
                    onNavigationActivated = { onLoggedIn(true) },
                    onLoggedOut = {
                        rootBackStack.remove(Route.Main)
                        if (rootBackStack.none { it is Route.Auth }) {
                            rootBackStack.add(Route.Auth)
                        }
                        onLoggedIn(false)
                    }
                )
            }
        }
    )
}
