package com.barakah354.sixqs.common.exceptions

import com.barakah354.sixqs.features.app.exceptions.BadRequestException
import com.barakah354.sixqs.features.app.exceptions.DeadlineExceededException
import com.barakah354.sixqs.features.app.exceptions.DocumentAlreadyExistsException
import com.barakah354.sixqs.features.app.exceptions.DocumentNotFoundException
import com.barakah354.sixqs.features.app.exceptions.InsufficientCreditsException
import com.barakah354.sixqs.features.app.exceptions.NetworkException
import com.barakah354.sixqs.features.app.exceptions.PermissionDeniedException
import com.barakah354.sixqs.features.app.exceptions.ResourceExhaustedException
import com.barakah354.sixqs.features.app.exceptions.TooManyRequestsException
import com.barakah354.sixqs.features.app.exceptions.UnavailableException
import com.barakah354.sixqs.features.app.exceptions.ValidationException
import com.barakah354.sixqs.features.auth.exceptions.InvalidCredentialsException
import com.barakah354.sixqs.features.auth.exceptions.InvalidEmailException
import com.barakah354.sixqs.features.auth.exceptions.RecentLoginRequiredException
import com.barakah354.sixqs.features.auth.exceptions.UnauthenticatedException
import com.barakah354.sixqs.features.auth.exceptions.UserAlreadyExistsException
import com.barakah354.sixqs.features.auth.exceptions.UserDisabledException
import com.barakah354.sixqs.features.auth.exceptions.UserNotFoundException
import com.barakah354.sixqs.features.auth.exceptions.WeakPasswordException

sealed class UiError {
    // Auth
    data object AccountNotFound : UiError()
    data object InvalidCredentials : UiError()
    data object Unauthorized : UiError()
    data object UserAlreadyExists : UiError()
    data object InvalidEmail : UiError()
    data class WeakPassword(val reason: String? = null) : UiError()
    data object UserDisabled : UiError()
    data object RecentLoginRequired : UiError()

    // Firestore & Operations
    data object PermissionDenied : UiError()
    data object Forbidden : UiError()
    data object NotFound : UiError()
    data object AlreadyExists : UiError()
    data object BadRequest : UiError()
    data object QuotaExceeded : UiError()
    data object ServiceUnavailable : UiError()
    data object Timeout : UiError()

    // Network & Rate Limit
    data object RateLimitExceeded : UiError()
    data object NetworkUnavailable : UiError()
    data object ServerUnreachable : UiError()

    // Client & Validation
    data object InsufficientCredits : UiError()
    data class Validation(val fields: Map<String, String>) : UiError()
    data class Unknown(val message: String?) : UiError()
}

fun Throwable.toUiError(): UiError = when (this) {
    // Auth exceptions
    is UserNotFoundException -> UiError.AccountNotFound
    is UserAlreadyExistsException -> UiError.UserAlreadyExists
    is InvalidCredentialsException -> UiError.InvalidCredentials
    is InvalidEmailException -> UiError.InvalidEmail
    is WeakPasswordException -> UiError.WeakPassword(this.reason)
    is UserDisabledException -> UiError.UserDisabled
    is RecentLoginRequiredException -> UiError.RecentLoginRequired
    is UnauthenticatedException -> UiError.Unauthorized
    is TooManyRequestsException -> UiError.RateLimitExceeded

    // Firestore exceptions
    is PermissionDeniedException -> UiError.PermissionDenied
    is DocumentNotFoundException -> UiError.NotFound
    is DocumentAlreadyExistsException -> UiError.AlreadyExists
    is ResourceExhaustedException -> UiError.QuotaExceeded
    is UnavailableException -> UiError.ServiceUnavailable
    is DeadlineExceededException -> UiError.Timeout

    // Common exceptions
    is InsufficientCreditsException -> UiError.InsufficientCredits
    is ValidationException -> UiError.Validation(this.errors)
    is NetworkException -> UiError.NetworkUnavailable
    is BadRequestException -> UiError.BadRequest

    // Fallbacks based on Firebase SDK exceptions or messages in cause chain
    else -> when {
        isNoInternetException() -> UiError.NetworkUnavailable
        isServerUnreachableException() -> UiError.ServerUnreachable
        else -> findFirebaseUiError() ?: UiError.Unknown(this.message)
    }
}

/**
 * Checks whether the error represents a server-side or service outage.
 */
fun Throwable.isServerError(): Boolean = when (toUiError()) {
    is UiError.ServerUnreachable,
    is UiError.ServiceUnavailable,
    -> true
    else -> {
        var cause: Throwable? = this
        while (cause != null) {
            val msg = cause.message.orEmpty()
            if (msg.contains("INTERNAL", ignoreCase = true) ||
                msg.contains("DATA_LOSS", ignoreCase = true)
            ) {
                return true
            }
            cause = cause.cause
        }
        false
    }
}

/**
 * Inspects exception names, error codes, and messages across the cause chain
 * for native or unhandled Firebase Auth and Firestore errors.
 */
private fun Throwable.findFirebaseUiError(): UiError? {
    var cause: Throwable? = this
    while (cause != null) {
        val name = cause::class.simpleName.orEmpty()
        val msg = cause.message.orEmpty()

        when {
            // Auth
            name.contains("FirebaseAuthInvalidUserException", ignoreCase = true) ||
                    msg.contains("user-not-found", ignoreCase = true) ||
                    msg.contains("ERROR_USER_NOT_FOUND", ignoreCase = true) -> return UiError.AccountNotFound

            name.contains("FirebaseAuthUserCollisionException", ignoreCase = true) ||
                    msg.contains("email-already-in-use", ignoreCase = true) ||
                    msg.contains("ERROR_EMAIL_ALREADY_IN_USE", ignoreCase = true) ||
                    msg.contains("account-exists-with-different-credential", ignoreCase = true) -> return UiError.UserAlreadyExists

            name.contains("FirebaseAuthInvalidCredentialsException", ignoreCase = true) ||
                    msg.contains("wrong-password", ignoreCase = true) ||
                    msg.contains("ERROR_WRONG_PASSWORD", ignoreCase = true) ||
                    msg.contains("invalid-credential", ignoreCase = true) ||
                    msg.contains("ERROR_INVALID_CREDENTIAL", ignoreCase = true) -> return UiError.InvalidCredentials

            name.contains("FirebaseAuthWeakPasswordException", ignoreCase = true) ||
                    msg.contains("weak-password", ignoreCase = true) ||
                    msg.contains("ERROR_WEAK_PASSWORD", ignoreCase = true) -> return UiError.WeakPassword()

            msg.contains("invalid-email", ignoreCase = true) ||
                    msg.contains("ERROR_INVALID_EMAIL", ignoreCase = true) -> return UiError.InvalidEmail

            msg.contains("user-disabled", ignoreCase = true) ||
                    msg.contains("ERROR_USER_DISABLED", ignoreCase = true) -> return UiError.UserDisabled

            name.contains("FirebaseAuthRecentLoginRequiredException", ignoreCase = true) ||
                    msg.contains("requires-recent-login", ignoreCase = true) ||
                    msg.contains("ERROR_REQUIRES_RECENT_LOGIN", ignoreCase = true) -> return UiError.RecentLoginRequired

            name.contains("FirebaseTooManyRequestsException", ignoreCase = true) ||
                    msg.contains("too-many-requests", ignoreCase = true) ||
                    msg.contains("ERROR_TOO_MANY_REQUESTS", ignoreCase = true) -> return UiError.RateLimitExceeded

            // Firestore
            msg.contains("PERMISSION_DENIED", ignoreCase = true) ||
                    msg.contains("permission-denied", ignoreCase = true) -> return UiError.PermissionDenied

            msg.contains("NOT_FOUND", ignoreCase = true) ||
                    msg.contains("not-found", ignoreCase = true) -> return UiError.NotFound

            msg.contains("ALREADY_EXISTS", ignoreCase = true) ||
                    msg.contains("already-exists", ignoreCase = true) -> return UiError.AlreadyExists

            msg.contains("RESOURCE_EXHAUSTED", ignoreCase = true) ||
                    msg.contains("resource-exhausted", ignoreCase = true) -> return UiError.QuotaExceeded

            msg.contains("UNAVAILABLE", ignoreCase = true) ||
                    msg.contains("unavailable", ignoreCase = true) -> return UiError.ServiceUnavailable

            msg.contains("DEADLINE_EXCEEDED", ignoreCase = true) ||
                    msg.contains("deadline-exceeded", ignoreCase = true) -> return UiError.Timeout

            msg.contains("UNAUTHENTICATED", ignoreCase = true) ||
                    msg.contains("unauthenticated", ignoreCase = true) -> return UiError.Unauthorized
        }
        cause = cause.cause
    }
    return null
}

private fun Throwable.isNoInternetException(): Boolean {
    var cause: Throwable? = this
    while (cause != null) {
        val name = cause::class.simpleName.orEmpty()
        val msg = cause.message.orEmpty()
        if (name.contains("FirebaseNetworkException", ignoreCase = true) ||
            name.contains("UnknownHostException", ignoreCase = true) ||
            name.contains("UnresolvedAddressException", ignoreCase = true) ||
            msg.contains("ENETUNREACH", ignoreCase = true) ||
            msg.contains("Network is unreachable", ignoreCase = true) ||
            msg.contains("EHOSTUNREACH", ignoreCase = true) ||
            msg.contains("No route to host", ignoreCase = true) ||
            msg.contains("Code=-1009", ignoreCase = true) ||
            msg.contains("Code=-1003", ignoreCase = true) ||
            msg.contains("appears to be offline", ignoreCase = true) ||
            msg.contains("network error", ignoreCase = true)
        ) {
            return true
        }
        cause = cause.cause
    }
    return false
}

private fun Throwable.isServerUnreachableException(): Boolean {
    var cause: Throwable? = this
    while (cause != null) {
        val name = cause::class.simpleName.orEmpty()
        val msg = cause.message.orEmpty()
        if (name.contains("ConnectException", ignoreCase = true) ||
            name.contains("SocketTimeoutException", ignoreCase = true) ||
            name.contains("SocketException", ignoreCase = true) ||
            name.contains("TimeoutException", ignoreCase = true) ||
            name.contains("TimeoutCancellationException", ignoreCase = true) ||
            name.contains("HttpTimeoutException", ignoreCase = true) ||
            name.contains("HttpRequestTimeoutException", ignoreCase = true) ||
            name.contains("ConnectTimeoutException", ignoreCase = true) ||
            msg.contains("ECONNREFUSED", ignoreCase = true) ||
            msg.contains("Connection refused", ignoreCase = true) ||
            msg.contains("failed to connect", ignoreCase = true) ||
            msg.contains("Could not connect to the server", ignoreCase = true) ||
            msg.contains("Code=-1004", ignoreCase = true) ||
            msg.contains("Code=-1001", ignoreCase = true) ||
            msg.contains("Timed out", ignoreCase = true)
        ) {
            return true
        }
        cause = cause.cause
    }
    return false
}
