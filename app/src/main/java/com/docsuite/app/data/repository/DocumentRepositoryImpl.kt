package com.docsuite.app.data.repository

import com.docsuite.app.data.local.db.dao.DocumentDao
import com.docsuite.app.data.local.db.entity.DocumentEntity
import com.docsuite.app.domain.model.Document
import com.docsuite.app.domain.model.DocumentType
import com.docsuite.app.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DocumentRepositoryImpl @Inject constructor(
    private val documentDao: DocumentDao
) : DocumentRepository {

    override fun getAllDocuments(): Flow<List<Document>> =
        documentDao.getAllDocuments().map { entities -> entities.map { it.toDomain() } }

    override fun getRecentDocuments(limit: Int): Flow<List<Document>> =
        documentDao.getRecentDocuments(limit).map { entities -> entities.map { it.toDomain() } }

    override fun getFavoriteDocuments(): Flow<List<Document>> =
        documentDao.getFavoriteDocuments().map { entities -> entities.map { it.toDomain() } }

    override fun getDocumentsInFolder(folderId: Long?): Flow<List<Document>> =
        documentDao.getDocumentsInFolder(folderId).map { entities -> entities.map { it.toDomain() } }

    override fun getDocumentsByType(type: DocumentType): Flow<List<Document>> {
        val mimeType = when (type) {
            DocumentType.PDF -> "application/pdf"
            DocumentType.DOCX -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            DocumentType.PPTX -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            DocumentType.XLSX -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            else -> ""
        }
        return documentDao.getDocumentsByType(mimeType).map { entities -> entities.map { it.toDomain() } }
    }

    override fun searchDocuments(query: String): Flow<List<Document>> =
        documentDao.searchDocuments("$query*").map { entities -> entities.map { it.toDomain() } }

    override fun getDocumentCount(): Flow<Int> = documentDao.getDocumentCount()

    override suspend fun getDocumentById(id: Long): Document? =
        documentDao.getDocumentById(id)?.toDomain()

    override suspend fun getDocumentByUri(uri: String): Document? =
        documentDao.getDocumentByUri(uri)?.toDomain()

    override suspend fun insertDocument(document: Document): Long =
        documentDao.insert(document.toEntity())

    override suspend fun updateDocument(document: Document) =
        documentDao.update(document.toEntity())

    override suspend fun deleteDocument(id: Long) =
        documentDao.deleteById(id)

    override suspend fun updateReadingPosition(id: Long, page: Int, zoom: Float) =
        documentDao.updateReadingPosition(id, page, zoom)

    override suspend fun toggleFavorite(id: Long) {
        val doc = documentDao.getDocumentById(id) ?: return
        documentDao.updateFavoriteStatus(id, !doc.isFavorite)
    }

    override suspend fun updateThumbnail(id: Long, path: String) =
        documentDao.updateThumbnailPath(id, path)

    override suspend fun updateExtractedText(id: Long, text: String?) =
        documentDao.updateExtractedText(id, text)

    override suspend fun updatePageCount(id: Long, count: Int) =
        documentDao.updatePageCount(id, count)

    // ── Mapping Functions ───────────────────────────────────────────────────

    private fun DocumentEntity.toDomain(): Document = Document(
        id = id,
        uri = uri,
        name = name,
        type = DocumentType.fromMimeType(mimeType),
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        createdAt = createdAt,
        modifiedAt = modifiedAt,
        lastOpenedAt = lastOpenedAt,
        lastReadPage = lastReadPage,
        lastZoomLevel = lastZoomLevel,
        pageCount = pageCount,
        folderId = folderId,
        isFavorite = isFavorite,
        isLocked = isLocked,
        thumbnailPath = thumbnailPath
    )

    private fun Document.toEntity(): DocumentEntity = DocumentEntity(
        id = id,
        uri = uri,
        name = name,
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        createdAt = createdAt,
        modifiedAt = modifiedAt,
        lastOpenedAt = lastOpenedAt,
        lastReadPage = lastReadPage,
        lastZoomLevel = lastZoomLevel,
        pageCount = pageCount,
        folderId = folderId,
        isFavorite = isFavorite,
        isLocked = isLocked,
        thumbnailPath = thumbnailPath
    )
}
