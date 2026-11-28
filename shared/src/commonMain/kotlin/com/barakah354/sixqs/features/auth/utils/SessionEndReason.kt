package com.barakah354.sixqs.features.auth.utils

sealed interface SessionEndReason {
    data object UserInitiated : SessionEndReason
    data object PasswordChanged : SessionEndReason
}