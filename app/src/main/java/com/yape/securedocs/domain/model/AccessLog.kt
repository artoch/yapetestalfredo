package com.yape.securedocs.domain.model

data class AccessLog(
    val id: String,
    val documentId: String,
    val accessTime: Long
)
