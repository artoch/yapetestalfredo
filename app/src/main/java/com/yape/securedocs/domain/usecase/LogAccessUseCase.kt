package com.yape.securedocs.domain.usecase
import com.yape.securedocs.domain.repository.DocumentRepository
import javax.inject.Inject
class LogAccessUseCase @Inject constructor(private val repository: DocumentRepository) {
    suspend operator fun invoke(documentId: String) = repository.logAccess(documentId)
}
