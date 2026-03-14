package com.yape.securedocs.data.local
import androidx.room.Database
import androidx.room.RoomDatabase
import com.yape.securedocs.data.local.entity.AccessLogEntity
import com.yape.securedocs.data.local.entity.DocumentEntity
import com.yape.securedocs.data.local.dao.DocumentDao

@Database(entities = [DocumentEntity::class, AccessLogEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract val documentDao: DocumentDao
}
