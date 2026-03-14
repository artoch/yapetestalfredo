package com.yape.securedocs.data.local.entity
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.yape.securedocs.domain.model.DocumentType

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: DocumentType,
    val filePath: String,
    val dateAdded: Long,
    val locationName: String?
)
