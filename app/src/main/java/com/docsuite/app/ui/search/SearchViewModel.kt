package com.docsuite.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docsuite.app.domain.model.Document
import com.docsuite.app.domain.usecase.document.SearchDocumentsUseCase
import com.docsuite.app.ui.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchDocumentsUseCase: SearchDocumentsUseCase
) : ViewModel() {

    private val _searchResults = MutableStateFlow<UiState<List<Document>>>(UiState.Idle)
    val searchResults: StateFlow<UiState<List<Document>>> = _searchResults.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private var searchJob: Job? = null

    /**
     * Debounced search — waits 300ms after last keystroke before querying.
     */
    fun search(query: String) {
        _query.value = query
        searchJob?.cancel()

        if (query.isBlank()) {
            _searchResults.value = UiState.Idle
            return
        }

        searchJob = viewModelScope.launch {
            delay(300) // Debounce
            _searchResults.value = UiState.Loading

            searchDocumentsUseCase(query)
                .catch { e ->
                    _searchResults.value = UiState.Error(e.message ?: "Search failed")
                }
                .collectLatest { results ->
                    _searchResults.value = if (results.isEmpty()) {
                        UiState.Empty
                    } else {
                        UiState.Success(results)
                    }
                }
        }
    }

    fun clearSearch() {
        _query.value = ""
        _searchResults.value = UiState.Idle
        searchJob?.cancel()
    }
}
