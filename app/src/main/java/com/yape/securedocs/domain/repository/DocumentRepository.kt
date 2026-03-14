package com.yape.securedocs.domain.repository

import com.yape.securedocs.domain.model.AccessLog
import com.yape.securedocs.domain.model.Document
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.io.InputStream

interface DocumentRepository {
    fun getDocuments(): Flow<List<Document>>
    suspend fun getDocumentById(id: String): Document?
    suspend fun saveDocument(document: Document, inputStream: InputStream)
    suspend fun deleteDocument(id: String)
    suspend fun getDecryptedFile(document: Document): File?
    
    suspend fun logAccess(documentId: String)
    suspend fun getAccessLogs(documentId: String): List<AccessLog>
}
