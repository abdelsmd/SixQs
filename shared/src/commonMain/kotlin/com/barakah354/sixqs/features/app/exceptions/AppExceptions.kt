package com.barakah354.sixqs.features.app.exceptions

import kotlin.time.Duration

/**
 * Base exception for application and business logic failures.
 *
 * Designed for Firebase and client operations in Kotlin Multiplatform.
 *
 * @property message Descriptive failure message.
 * @property errorCode Error code string (e.g. Firestore error codes like "permission-denied").
 * @property additionalData Optional contextual key-value pairs (e.g. invalid fields, document ID, etc.).
 * @property cause Optional underlying throwable that triggered this exception.
 */
open class AppBusinessException(
    message: String,
    val errorCode: String? = null,
    val additionalData: Map<String, String>? = null,
    cause: Throwable? = null,
) : RuntimeException(message, cause)

// ============================================================================
// Firebase Firestore Exceptions
// ============================================================================

open class FirestoreException(
    message: String,
    errorCode: String? = null,
    additionalData: Map<String, String>? = null,
    cause: Throwable? = null,
) : AppBusinessException(message = message, errorCode = errorCode, additionalData = additionalData, cause = cause)

/** Thrown when caller has insufficient permissions. (Firestore: PERMISSION_DENIED) */
class PermissionDeniedException(
    message: String = "Missing or insufficient permissions",
    cause: Throwable? = null,
) : FirestoreException(message = message, errorCode = "permission-denied", cause = cause)

/** Thrown when requested document was not found. (Firestore: NOT_FOUND) */
class DocumentNotFoundException(
    message: String = "Requested document was not found",
    cause: Throwable? = null,
) : FirestoreException(message = message, errorCode = "not-found", cause = cause)

/** Thrown when a document that we attempted to create already exists. (Firestore: ALREADY_EXISTS) */
class DocumentAlreadyExistsException(
    message: String = "Document already exists",
    cause: Throwable? = null,
) : FirestoreException(message = message, errorCode = "already-exists", cause = cause)

/** Thrown when resource quota has been exhausted. (Firestore: RESOURCE_EXHAUSTED) */
class ResourceExhaustedException(
    message: String = "Resource quota has been exhausted",
    cause: Throwable? = null,
) : FirestoreException(message = message, errorCode = "resource-exhausted", cause = cause)

/** Thrown when Firestore service is currently unavailable or offline without cache. (Firestore: UNAVAILABLE) */
class UnavailableException(
    message: String = "Firestore service is currently unavailable",
    cause: Throwable? = null,
) : FirestoreException(message = message, errorCode = "unavailable", cause = cause)

/** Thrown when Firestore operation deadline expired. (Firestore: DEADLINE_EXCEEDED) */
class DeadlineExceededException(
    message: String = "Operation timed out",
    cause: Throwable? = null,
) : FirestoreException(message = message, errorCode = "deadline-exceeded", cause = cause)

// ============================================================================
// Common Client & General Exceptions
// ============================================================================

/** Thrown when local client form or parameter validation fails. */
class ValidationException(
    val errors: Map<String, String>,
    message: String = "Validation failed",
    cause: Throwable? = null,
) : AppBusinessException(
    message = message,
    errorCode = "validation-error",
    additionalData = errors,
    cause = cause,
)

/** Thrown when device has no network connectivity or network request fails. */
class NetworkException(
    message: String = "Network connection unavailable",
    cause: Throwable? = null,
) : AppBusinessException(message = message, errorCode = "network-error", cause = cause)

class BadRequestException(
    message: String = "Bad request",
    errorCode: String? = "bad-request",
    cause: Throwable? = null,
) : AppBusinessException(message = message, errorCode = errorCode, cause = cause)

/** Thrown when rate limiting or too many requests occur. (Firebase: too-many-requests) */
class TooManyRequestsException(
    message: String = "Too many requests. Please try again later.",
    val retryAfter: Duration? = null,
    cause: Throwable? = null,
) : AppBusinessException(message = message, errorCode = "too-many-requests", cause = cause)

/** Thrown when user has no remaining analysis credits. */
class InsufficientCreditsException(
    message: String = "Insufficient credits to perform a new analysis",
    cause: Throwable? = null,
) : AppBusinessException(message = message, errorCode = "insufficient-credits", cause = cause)

// Aliases for compatibility
typealias NotFoundException = DocumentNotFoundException
typealias ForbiddenException = PermissionDeniedException
typealias RateLimitExceededException = TooManyRequestsException
