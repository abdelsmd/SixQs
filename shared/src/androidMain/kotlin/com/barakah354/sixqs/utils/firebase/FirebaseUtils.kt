package com.barakah354.sixqs.utils.firebase

import com.barakah354.sixqs.features.app.exceptions.DeadlineExceededException
import com.barakah354.sixqs.features.app.exceptions.DocumentNotFoundException
import com.barakah354.sixqs.features.app.exceptions.FirestoreException
import com.barakah354.sixqs.features.app.exceptions.NetworkException
import com.barakah354.sixqs.features.app.exceptions.PermissionDeniedException
import com.barakah354.sixqs.features.app.exceptions.ResourceExhaustedException
import com.barakah354.sixqs.features.app.exceptions.TooManyRequestsException
import com.barakah354.sixqs.features.app.exceptions.UnavailableException
import com.barakah354.sixqs.features.auth.exceptions.AuthException
import com.barakah354.sixqs.features.auth.exceptions.InvalidCredentialsException
import com.barakah354.sixqs.features.auth.exceptions.InvalidEmailException
import com.barakah354.sixqs.features.auth.exceptions.RecentLoginRequiredException
import com.barakah354.sixqs.features.auth.exceptions.UserAlreadyExistsException
import com.barakah354.sixqs.features.auth.exceptions.UserDisabledException
import com.barakah354.sixqs.features.auth.exceptions.UserNotFoundException
import com.barakah354.sixqs.features.auth.exceptions.WeakPasswordException
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Awaits a Google Play Services / Firebase [Task] inside a suspending coroutine.
 */
suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) {
            @Suppress("UNCHECKED_CAST")
            cont.resume(task.result as T)
        } else {
            cont.resumeWithException(task.exception ?: IllegalStateException("Firebase task failed"))
        }
    }
}

/**
 * Executes a Firebase/Firestore [block], preserving [CancellationException] and mapping
 * Firebase SDK exceptions to domain [com.barakah354.sixqs.features.app.exceptions.AppBusinessException]s.
 */
suspend inline fun <T> safeFirebaseCall(crossinline block: suspend () -> T): T {
    return try {
        block()
    } catch (c: CancellationException) {
        throw c
    } catch (e: Throwable) {
        throw e.toAppException()
    }
}

/**
 * Maps Firebase Auth, Firestore, network, and rate-limit exceptions to app domain exceptions.
 */
fun Throwable.toAppException(): Throwable = when (this) {
    is AuthException,
    is FirestoreException,
    is NetworkException,
    is TooManyRequestsException -> this

    is FirebaseAuthWeakPasswordException -> WeakPasswordException(
        message = reason ?: message ?: "Password does not meet strength requirements",
        reason = reason,
        cause = this,
    )

    is FirebaseAuthInvalidCredentialsException -> {
        if (errorCode == "ERROR_INVALID_EMAIL") {
            InvalidEmailException(cause = this)
        } else {
            InvalidCredentialsException(cause = this)
        }
    }

    is FirebaseAuthInvalidUserException -> {
        if (errorCode == "ERROR_USER_DISABLED") {
            UserDisabledException(cause = this)
        } else {
            UserNotFoundException(cause = this)
        }
    }

    is FirebaseAuthUserCollisionException -> UserAlreadyExistsException(cause = this)

    is FirebaseAuthRecentLoginRequiredException -> RecentLoginRequiredException(cause = this)

    is FirebaseTooManyRequestsException -> TooManyRequestsException(cause = this)

    is FirebaseNetworkException -> NetworkException(cause = this)

    is FirebaseAuthException -> AuthException(
        message = message ?: "Authentication failed",
        errorCode = errorCode,
        cause = this,
    )

    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> PermissionDeniedException(cause = this)
        FirebaseFirestoreException.Code.NOT_FOUND -> DocumentNotFoundException(cause = this)
        FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED -> ResourceExhaustedException(cause = this)
        FirebaseFirestoreException.Code.UNAVAILABLE -> UnavailableException(cause = this)
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> DeadlineExceededException(cause = this)
        else -> FirestoreException(
            message = message ?: "Firestore error",
            errorCode = code.name,
            cause = this,
        )
    }

    else -> {
        val msg = message.orEmpty()
        when {
            msg.contains("DEADLINE_EXCEEDED", ignoreCase = true) -> DeadlineExceededException(cause = this)
            msg.contains("UNAVAILABLE", ignoreCase = true) -> UnavailableException(cause = this)
            msg.contains("RESOURCE_EXHAUSTED", ignoreCase = true) -> ResourceExhaustedException(cause = this)
            else -> this
        }
    }
}
