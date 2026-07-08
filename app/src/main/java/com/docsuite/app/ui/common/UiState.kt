package com.docsuite.app.ui.common

/**
 * Sealed class representing the possible states of a UI screen.
 * Used by ViewModels to communicate state changes to Fragments.
 */
sealed class UiState<out T> {
    /** Initial empty state before any data is loaded */
    data object Idle : UiState<Nothing>()

    /** Data is being loaded for the first time */
    data object Loading : UiState<Nothing>()

    /** Data loaded successfully */
    data class Success<T>(val data: T) : UiState<T>()

    /** An error occurred */
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>()

    /** Content is empty (e.g., no documents found) */
    data object Empty : UiState<Nothing>()

    val isLoading: Boolean get() = this is Loading
    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error

    /**
     * Returns the data if this is a [Success] state, null otherwise.
     */
    fun dataOrNull(): T? = (this as? Success)?.data
}
