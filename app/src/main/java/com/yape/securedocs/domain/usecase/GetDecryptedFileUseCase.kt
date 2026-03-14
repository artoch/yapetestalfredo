package com.yape.securedocs.domain.usecase
import com.yape.securedocs.domain.model.Document
import com.yape.securedocs.domain.repository.DocumentRepository
import java.io.File
import javax.inject.Inject
class GetDecryptedFileUseCase @Inject constructor(private val repository: DocumentRepository) {
    suspend operator fun invoke(document: Document): File? = repository.getDecryptedFile(document)
}
