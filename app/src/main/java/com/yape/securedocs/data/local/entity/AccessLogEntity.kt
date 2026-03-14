package com.yape.securedocs.data.local.entity
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "access_logs")
data class AccessLogEntity(
    @PrimaryKey val id: String,
    val documentId: String,
    val accessTime: Long
)
