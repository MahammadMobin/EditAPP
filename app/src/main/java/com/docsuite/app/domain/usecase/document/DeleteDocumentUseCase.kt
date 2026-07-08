package com.docsuite.app.domain.usecase.document

import com.docsuite.app.domain.repository.DocumentRepository
import javax.inject.Inject

class DeleteDocumentUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(documentId: Long) {
        repository.deleteDocument(documentId)
    }
}
