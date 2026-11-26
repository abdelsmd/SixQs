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
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.barakah354.sixqs.features.auth.screens.ForgotPasswordRoute
import com.barakah354.sixqs.features.auth.screens.LoginRoute
import com.barakah354.sixqs.features.auth.screens.RegisterRoute
import com.barakah354.sixqs.navigation.Route
import com.barakah354.sixqs.utils.languages.LanguageManager.currentLanguage
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

// ------------------------------------ SERIALIZATION
private val AuthNavigationSerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(Route.Auth.Login::class, Route.Auth.Login.serializer())
        subclass(Route.Auth.Register::class, Route.Auth.Register.serializer())
        subclass(Route.Auth.ForgotPassword::class, Route.Auth.ForgotPassword.serializer())
    }
}

// ------------------------------------ NAVIGATION
@Composable
fun AuthNavigation(
    modifier: Modifier = Modifier,
    onAuthenticated: () -> Unit,
) {
    // -------------------------------------------------- Declarations
    val activeBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration { serializersModule = AuthNavigationSerializersModule },
        Route.Auth.Login
    )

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
                            entry<Route.Auth.Login> {
                                LoginRoute(
                                    onLoginSuccess = onAuthenticated,
                                    goToRegister = {
                                        if (activeBackStack.none { it is Route.Auth.Register }) {
                                            activeBackStack.add(Route.Auth.Register)
                                        }
                                    },
                                    goToForgotPassword = {
                                        if (activeBackStack.none { it is Route.Auth.ForgotPassword }) {
                                            activeBackStack.add(Route.Auth.ForgotPassword)
                                        }
                                    }
                                )
                            }

                            entry<Route.Auth.Register> {
                                RegisterRoute(
                                    onRegisterSuccess = onAuthenticated,
                                    onBackClick = {
                                        if (activeBackStack.size > 1) activeBackStack.removeLastOrNull()
                                    }
                                )
                            }

                            entry<Route.Auth.ForgotPassword> {
                                ForgotPasswordRoute(
                                    onBackClick = {
                                        if (activeBackStack.size > 1) activeBackStack.removeLastOrNull()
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
