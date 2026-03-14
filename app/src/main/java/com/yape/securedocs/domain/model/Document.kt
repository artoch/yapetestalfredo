package com.yape.securedocs.domain.model

data class Document(
    val id: String,
    val name: String,
    val type: DocumentType,
    val filePath: String,
    val dateAdded: Long,
    val locationName: String?
)

enum class DocumentType {
    PDF, IMAGE
}
