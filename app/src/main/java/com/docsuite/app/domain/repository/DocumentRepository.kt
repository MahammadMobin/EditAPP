package com.docsuite.app.domain.repository

import com.docsuite.app.domain.model.Document
import com.docsuite.app.domain.model.DocumentType
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for document operations.
 * Implementation handles the mapping between domain models and Room entities.
 */
interface DocumentRepository {
    fun getAllDocuments(): Flow<List<Document>>
    fun getRecentDocuments(limit: Int = 20): Flow<List<Document>>
    fun getFavoriteDocuments(): Flow<List<Document>>
    fun getDocumentsInFolder(folderId: Long?): Flow<List<Document>>
    fun getDocumentsByType(type: DocumentType): Flow<List<Document>>
    fun searchDocuments(query: String): Flow<List<Document>>
    fun getDocumentCount(): Flow<Int>

    suspend fun getDocumentById(id: Long): Document?
    suspend fun getDocumentByUri(uri: String): Document?
    suspend fun insertDocument(document: Document): Long
    suspend fun updateDocument(document: Document)
    suspend fun deleteDocument(id: Long)
    suspend fun updateReadingPosition(id: Long, page: Int, zoom: Float)
    suspend fun toggleFavorite(id: Long)
    suspend fun updateThumbnail(id: Long, path: String)
    suspend fun updateExtractedText(id: Long, text: String?)
    suspend fun updatePageCount(id: Long, count: Int)
}
