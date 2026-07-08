package com.docsuite.app.domain.usecase.document

import com.docsuite.app.domain.model.Document
import com.docsuite.app.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoriteDocumentsUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    operator fun invoke(): Flow<List<Document>> = repository.getFavoriteDocuments()
}
