package com.docsuite.app.domain.usecase.document

import android.net.Uri
import com.docsuite.app.data.source.FileSystemSource
import com.docsuite.app.data.source.ThumbnailGenerator
import com.docsuite.app.domain.model.Document
import com.docsuite.app.domain.model.DocumentType
import com.docsuite.app.domain.repository.DocumentRepository
import javax.inject.Inject

/**
 * Opens a document by URI:
 * 1. Persists URI permission for future access
 * 2. Resolves file metadata (name, size, MIME type)
 * 3. Inserts or updates the document in the local database
 * 4. Updates the "last opened" timestamp
 * 5. Triggers thumbnail generation for PDFs
 *
 * Returns the domain Document model for navigation to the appropriate viewer.
 */
class OpenDocumentUseCase @Inject constructor(
    private val documentRepository: DocumentRepository,
    private val fileSystemSource: FileSystemSource,
    private val thumbnailGenerator: ThumbnailGenerator
) {
    suspend operator fun invoke(uri: Uri): Result<Document> {
        return try {
            // Persist URI permission across reboots
            fileSystemSource.persistUriPermission(uri)

            // Check if already in database
            val existing = documentRepository.getDocumentByUri(uri.toString())
            if (existing != null) {
                documentRepository.updateReadingPosition(
                    existing.id, existing.lastReadPage, existing.lastZoomLevel
                )
                return Result.success(existing)
            }

            // Resolve metadata from content resolver
            val metadata = fileSystemSource.getFileMetadata(uri)
                ?: return Result.failure(IllegalStateException("Cannot read file metadata"))

            val document = Document(
                uri = uri.toString(),
                name = metadata.name,
                type = DocumentType.fromMimeType(metadata.mimeType),
                mimeType = metadata.mimeType,
                sizeBytes = metadata.sizeBytes,
                createdAt = System.currentTimeMillis(),
                modifiedAt = System.currentTimeMillis(),
                lastOpenedAt = System.currentTimeMillis()
            )

            val id = documentRepository.insertDocument(document)
            val savedDocument = document.copy(id = id)

            // Generate thumbnail in background (best-effort, non-blocking for the caller)
            if (savedDocument.type == DocumentType.PDF) {
                val thumbPath = thumbnailGenerator.generatePdfThumbnail(uri, id)
                if (thumbPath != null) {
                    documentRepository.updateThumbnail(id, thumbPath)
                }
            }

            Result.success(savedDocument)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
