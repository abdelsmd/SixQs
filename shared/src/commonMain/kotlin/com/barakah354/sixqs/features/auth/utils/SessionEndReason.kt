package com.barakah354.sixqs.features.auth.utils

sealed interface SessionEndReason {
    data object UserInitiated : SessionEndReason
    data object Unauthorized : SessionEndReason
    data object PasswordChanged : SessionEndReason
    data object PhoneNumberChanged : SessionEndReason
}