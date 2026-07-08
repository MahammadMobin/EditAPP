package com.docsuite.app.ui.pdf.viewer

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docsuite.app.domain.model.Annotation
import com.docsuite.app.domain.model.AnnotationType
import com.docsuite.app.domain.model.Bookmark
import com.docsuite.app.domain.model.Document
import com.docsuite.app.domain.repository.AnnotationRepository
import com.docsuite.app.domain.repository.BookmarkRepository
import com.docsuite.app.domain.repository.DocumentRepository
import com.docsuite.app.ui.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PdfViewerViewModel @Inject constructor(
    private val documentRepository: DocumentRepository,
    private val annotationRepository: AnnotationRepository,
    private val bookmarkRepository: BookmarkRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val documentId: Long = savedStateHandle["documentId"] ?: -1L

    private val _document = MutableStateFlow<UiState<Document>>(UiState.Loading)
    val document: StateFlow<UiState<Document>> = _document.asStateFlow()

    private val _annotations = MutableStateFlow<List<Annotation>>(emptyList())
    val annotations: StateFlow<List<Annotation>> = _annotations.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    init {
        if (documentId > 0) {
            loadDocument()
            loadAnnotations()
            loadBookmarks()
        }
    }

    private fun loadDocument() {
        viewModelScope.launch {
            val doc = documentRepository.getDocumentById(documentId)
            if (doc != null) {
                _document.value = UiState.Success(doc)
                _currentPage.value = doc.lastReadPage
            } else {
                _document.value = UiState.Error("Document not found")
            }
        }
    }

    private fun loadAnnotations() {
        viewModelScope.launch {
            annotationRepository.getAnnotationsForDocument(documentId)
                .collectLatest { _annotations.value = it }
        }
    }

    private fun loadBookmarks() {
        viewModelScope.launch {
            bookmarkRepository.getBookmarksForDocument(documentId)
                .collectLatest { _bookmarks.value = it }
        }
    }

    fun updateCurrentPage(page: Int) {
        _currentPage.value = page
    }

    fun saveReadingPosition(page: Int, zoom: Float) {
        viewModelScope.launch {
            documentRepository.updateReadingPosition(documentId, page, zoom)
        }
    }

    fun addHighlight(pageNumber: Int, x: Float, y: Float, width: Float, height: Float, color: String) {
        viewModelScope.launch {
            annotationRepository.insertAnnotation(
                Annotation(
                    documentId = documentId,
                    pageNumber = pageNumber,
                    type = AnnotationType.HIGHLIGHT,
                    x = x, y = y, width = width, height = height,
                    color = color
                )
            )
        }
    }

    fun addFreehandAnnotation(pageNumber: Int, pathPoints: List<Pair<Float, Float>>, color: String, strokeWidth: Float) {
        val pathData = buildString {
            pathPoints.forEachIndexed { index, (x, y) ->
                if (index == 0) {
                    append("moveTo:$x,$y")
                } else {
                    append("|lineTo:$x,$y")
                }
            }
        }
        viewModelScope.launch {
            annotationRepository.insertAnnotation(
                Annotation(
                    documentId = documentId,
                    pageNumber = pageNumber,
                    type = AnnotationType.FREEHAND,
                    pathData = pathData,
                    color = color,
                    strokeWidth = strokeWidth,
                    opacity = 1.0f
                )
            )
        }
    }

    fun addTextNote(pageNumber: Int, x: Float, y: Float, text: String) {
        viewModelScope.launch {
            annotationRepository.insertAnnotation(
                Annotation(
                    documentId = documentId,
                    pageNumber = pageNumber,
                    type = AnnotationType.TEXT_NOTE,
                    x = x, y = y,
                    text = text,
                    color = "#FF9800"
                )
            )
        }
    }

    fun deleteAnnotation(annotationId: Long) {
        viewModelScope.launch {
            annotationRepository.deleteAnnotation(annotationId)
        }
    }

    fun addBookmark(pageNumber: Int, label: String? = null) {
        viewModelScope.launch {
            bookmarkRepository.insertBookmark(
                Bookmark(
                    documentId = documentId,
                    pageNumber = pageNumber,
                    label = label ?: "Page ${pageNumber + 1}"
                )
            )
        }
    }

    fun deleteBookmark(bookmark: Bookmark) {
        viewModelScope.launch {
            bookmarkRepository.deleteBookmark(bookmark)
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            documentRepository.toggleFavorite(documentId)
            loadDocument() // Refresh
        }
    }
}
