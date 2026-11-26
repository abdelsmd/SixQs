package com.barakah354.sixqs.domain

import com.barakah354.sixqs.common.exceptions.UiError

/**
 * A general UI state sealed interface representing Loading, Error and Success states.
 *
 * @param T The type of data held in the [Success] state.
 */
sealed interface UiState<out T> {
    /**
     * Represents the loading state of a UI component.
     */
    data object Loading : UiState<Nothing>

    /**
     * Represents an error state containing the [error].
     * Used for special errors like not found.
     *
     * @property error The UI error that occurred.
     */
    data class Error(val error: UiError) : UiState<Nothing>

    /**
     * Represents a successful state, containing the resulting [data].
     *
     * @param T The type of data.
     * @property data The data returned by the operation.
     */
    data class Success<out T>(val data: T) : UiState<T>
}