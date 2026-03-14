package com.yape.securedocs.domain.usecase

import com.yape.securedocs.domain.model.Document
import com.yape.securedocs.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDocumentsUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    operator fun invoke(): Flow<List<Document>> = repository.getDocuments()
}
