package com.docsuite.app.ui.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docsuite.app.domain.model.Document
import com.docsuite.app.domain.usecase.document.DeleteDocumentUseCase
import com.docsuite.app.domain.usecase.document.GetRecentDocumentsUseCase
import com.docsuite.app.domain.usecase.document.OpenDocumentUseCase
import com.docsuite.app.domain.usecase.document.ToggleFavoriteUseCase
import com.docsuite.app.domain.repository.DocumentRepository
import com.docsuite.app.ui.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRecentDocumentsUseCase: GetRecentDocumentsUseCase,
    private val openDocumentUseCase: OpenDocumentUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val deleteDocumentUseCase: DeleteDocumentUseCase,
    private val documentRepository: DocumentRepository
) : ViewModel() {

    private val _recentDocuments = MutableStateFlow<UiState<List<Document>>>(UiState.Loading)
    val recentDocuments: StateFlow<UiState<List<Document>>> = _recentDocuments.asStateFlow()

    private val _allDocuments = MutableStateFlow<UiState<List<Document>>>(UiState.Loading)
    val allDocuments: StateFlow<UiState<List<Document>>> = _allDocuments.asStateFlow()

    /** One-shot navigation events */
    private val _openDocumentEvent = MutableSharedFlow<Document>()
    val openDocumentEvent: SharedFlow<Document> = _openDocumentEvent.asSharedFlow()

    private val _errorEvent = MutableSharedFlow<String>()
    val errorEvent: SharedFlow<String> = _errorEvent.asSharedFlow()

    init {
        loadRecentDocuments()
        loadAllDocuments()
    }

    private fun loadRecentDocuments() {
        viewModelScope.launch {
            getRecentDocumentsUseCase(limit = 10)
                .catch { e ->
                    _recentDocuments.value = UiState.Error(e.message ?: "Failed to load recents")
                }
                .collect { docs ->
                    _recentDocuments.value = if (docs.isEmpty()) UiState.Empty else UiState.Success(docs)
                }
        }
    }

    private fun loadAllDocuments() {
        viewModelScope.launch {
            documentRepository.getAllDocuments()
                .catch { e ->
                    _allDocuments.value = UiState.Error(e.message ?: "Failed to load documents")
                }
                .collect { docs ->
                    _allDocuments.value = if (docs.isEmpty()) UiState.Empty else UiState.Success(docs)
                }
        }
    }

    fun onFileSelected(uri: Uri) {
        viewModelScope.launch {
            val result = openDocumentUseCase(uri)
            result.onSuccess { document ->
                _openDocumentEvent.emit(document)
            }.onFailure { e ->
                _errorEvent.emit(e.message ?: "Failed to open file")
            }
        }
    }

    fun toggleFavorite(documentId: Long) {
        viewModelScope.launch {
            toggleFavoriteUseCase(documentId)
        }
    }

    fun deleteDocument(documentId: Long) {
        viewModelScope.launch {
            deleteDocumentUseCase(documentId)
        }
    }
}
