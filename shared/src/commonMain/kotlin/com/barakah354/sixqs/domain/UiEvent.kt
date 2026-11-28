package com.barakah354.sixqs.domain

import com.barakah354.sixqs.common.exceptions.UiError

/**
 * A generic UI event interface for one-time side effects (navigation, snackbars, dialog triggers)
 * emitted from ViewModels to Screens via Channel/Flow.
 *
 * @param T The type of payload returned upon success (e.g. Unit, String, or custom result payload).
 */
sealed interface UiEvent<out T> {
    /**
     * Represents a successful action with an optional result payload [data].
     *
     * @param T The type of data.
     * @property data The resulting payload.
     */
    data class Success<out T>(val data: T) : UiEvent<T>

    /**
     * Represents a failed action containing a [UiError].
     *
     * @property error The error details.
     */
    data class Error(val error: UiError) : UiEvent<Nothing>
}