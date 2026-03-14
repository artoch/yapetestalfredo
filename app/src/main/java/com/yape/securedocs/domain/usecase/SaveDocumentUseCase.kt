package com.yape.securedocs.domain.usecase

import com.yape.securedocs.domain.model.Document
import com.yape.securedocs.domain.repository.DocumentRepository
import java.io.InputStream
import javax.inject.Inject

class SaveDocumentUseCase @Inject constructor(
    private val repository: DocumentRepository
) {
    suspend operator fun invoke(document: Document, inputStream: InputStream) {
        repository.saveDocument(document, inputStream)
    }
}
