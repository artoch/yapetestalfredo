package com.yape.securedocs.domain.usecase
import com.yape.securedocs.domain.repository.DocumentRepository
import javax.inject.Inject
class DeleteDocumentUseCase @Inject constructor(private val repository: DocumentRepository) {
    suspend operator fun invoke(id: String) = repository.deleteDocument(id)
}
