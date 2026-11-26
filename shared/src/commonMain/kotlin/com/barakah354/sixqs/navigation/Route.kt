package com.barakah354.sixqs.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {

    @Serializable
    data object Loading : Route

    @Serializable
    data object Auth : Route {

        @Serializable
        data object Login : Route

        @Serializable
        data object Register : Route

        @Serializable
        data object ForgotPassword : Route

    }

    @Serializable
    data object Main : Route {

        @Serializable
        data object Home : Route

        @Serializable
        data class Analysis(
            val url: String? = null,
            val analysisId: String? = null,
        ) : Route

        @Serializable
        data object History : Route

        @Serializable
        data object Settings : Route

    }


}