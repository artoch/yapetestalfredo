package com.yape.securedocs.data.repository

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import com.yape.securedocs.data.local.dao.DocumentDao
import com.yape.securedocs.data.local.entity.AccessLogEntity
import com.yape.securedocs.data.local.entity.DocumentEntity
import com.yape.securedocs.domain.model.AccessLog
import com.yape.securedocs.domain.model.Document
import com.yape.securedocs.domain.repository.DocumentRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.util.UUID
import javax.inject.Inject

class DocumentRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val documentDao: DocumentDao
) : DocumentRepository {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    override fun getDocuments(): Flow<List<Document>> {
        return documentDao.getDocuments().map { entities ->
            entities.map {
                Document(
                    id = it.id,
                    name = it.name,
                    type = it.type,
                    filePath = it.filePath,
                    dateAdded = it.dateAdded,
                    locationName = it.locationName
                )
            }
        }
    }

    override suspend fun getDocumentById(id: String): Document? {
        return documentDao.getDocumentById(id)?.let {
            Document(id = it.id, name = it.name, type = it.type, filePath = it.filePath, dateAdded = it.dateAdded, locationName = it.locationName)
        }
    }

    override suspend fun saveDocument(document: Document, inputStream: InputStream) {
        withContext(Dispatchers.IO) {
            val file = File(context.filesDir, "secured_${document.id}.enc")
            if (file.exists()) file.delete()
            
            val encryptedFile = EncryptedFile.Builder(
                context,
                file,
                masterKey,
                EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
            ).build()

            encryptedFile.openFileOutput().use { outputStream ->
                inputStream.copyTo(outputStream)
            }

            documentDao.insertDocument(
                DocumentEntity(
                    id = document.id,
                    name = document.name,
                    type = document.type,
                    filePath = file.absolutePath,
                    dateAdded = document.dateAdded,
                    locationName = document.locationName
                )
            )
        }
    }

    override suspend fun deleteDocument(id: String) {
        withContext(Dispatchers.IO) {
            val document = documentDao.getDocumentById(id)
            document?.let {
                val file = File(it.filePath)
                if (file.exists()) file.delete()
                documentDao.deleteDocument(id)
            }
        }
    }

    override suspend fun getDecryptedFile(document: Document): File? {
        return withContext(Dispatchers.IO) {
            val encryptedFileObj = File(document.filePath)
            if (!encryptedFileObj.exists()) return@withContext null
            
            val encryptedFile = EncryptedFile.Builder(
                context,
                encryptedFileObj,
                masterKey,
                EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
            ).build()

            val tempFile = File(context.cacheDir, "decrypted_${document.name}")
            if (tempFile.exists()) tempFile.delete()

            encryptedFile.openFileInput().use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            tempFile
        }
    }

    override suspend fun logAccess(documentId: String) {
        documentDao.insertAccessLog(
            AccessLogEntity(
                id = UUID.randomUUID().toString(),
                documentId = documentId,
                accessTime = System.currentTimeMillis()
            )
        )
    }

    override suspend fun getAccessLogs(documentId: String): List<AccessLog> {
        return documentDao.getAccessLogs(documentId).map {
            AccessLog(id = it.id, documentId = it.documentId, accessTime = it.accessTime)
        }
    }
}
