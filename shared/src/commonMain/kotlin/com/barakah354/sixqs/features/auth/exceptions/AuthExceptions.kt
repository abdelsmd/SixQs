package com.barakah354.sixqs.features.auth.exceptions

import com.barakah354.sixqs.features.app.exceptions.AppBusinessException

// ============================================================================
// Firebase Auth Exceptions
// ============================================================================

open class AuthException(
    message: String,
    errorCode: String? = null,
    additionalData: Map<String, String>? = null,
    cause: Throwable? = null,
) : AppBusinessException(message = message, errorCode = errorCode, additionalData = additionalData, cause = cause)

/** Thrown when an account corresponding to the identifier does not exist. (Firebase: user-not-found) */
class UserNotFoundException(
    message: String = "User account not found",
    cause: Throwable? = null,
) : AuthException(message = message, errorCode = "user-not-found", cause = cause)

/** Thrown when trying to create an account that already exists. (Firebase: email-already-in-use) */
class UserAlreadyExistsException(
    message: String = "An account with this email or credential already exists",
    cause: Throwable? = null,
) : AuthException(message = message, errorCode = "email-already-in-use", cause = cause)

/** Thrown when credentials (e.g. password) are invalid or wrong. (Firebase: wrong-password / invalid-credential) */
class InvalidCredentialsException(
    message: String = "Invalid credentials provided",
    cause: Throwable? = null,
) : AuthException(message = message, errorCode = "invalid-credential", cause = cause)

/** Thrown when an email address is malformed. (Firebase: invalid-email) */
class InvalidEmailException(
    message: String = "Invalid email address format",
    cause: Throwable? = null,
) : AuthException(message = message, errorCode = "invalid-email", cause = cause)

/** Thrown when a password does not meet security requirements. (Firebase: weak-password) */
class WeakPasswordException(
    message: String = "Password does not meet strength requirements",
    val reason: String? = null,
    cause: Throwable? = null,
) : AuthException(message = message, errorCode = "weak-password", cause = cause)

/** Thrown when an account has been disabled by an administrator. (Firebase: user-disabled) */
class UserDisabledException(
    message: String = "User account has been disabled",
    cause: Throwable? = null,
) : AuthException(message = message, errorCode = "user-disabled", cause = cause)

/** Thrown when an action requires recent login. (Firebase: requires-recent-login) */
class RecentLoginRequiredException(
    message: String = "Sensitive operation requires recent authentication. Please sign in again.",
    cause: Throwable? = null,
) : AuthException(message = message, errorCode = "requires-recent-login", cause = cause)

/** Thrown when user session is unauthenticated or token expired. (Firebase: unauthenticated) */
class UnauthenticatedException(
    message: String = "User session is unauthenticated or expired",
    cause: Throwable? = null,
) : AuthException(message = message, errorCode = "unauthenticated", cause = cause)
