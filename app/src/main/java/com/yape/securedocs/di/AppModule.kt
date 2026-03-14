package com.yape.securedocs.di

import android.content.Context
import androidx.room.Room
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.yape.securedocs.data.local.AppDatabase
import com.yape.securedocs.data.local.dao.DocumentDao
import com.yape.securedocs.data.repository.DocumentRepositoryImpl
import com.yape.securedocs.data.repository.LocationRepositoryImpl
import com.yape.securedocs.domain.repository.DocumentRepository
import com.yape.securedocs.domain.repository.LocationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "securedocs_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideDocumentDao(database: AppDatabase): DocumentDao {
        return database.documentDao
    }

    @Provides
    @Singleton
    fun provideDocumentRepository(
        @ApplicationContext context: Context,
        documentDao: DocumentDao
    ): DocumentRepository {
        return DocumentRepositoryImpl(context, documentDao)
    }

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(@ApplicationContext context: Context): FusedLocationProviderClient {
        return LocationServices.getFusedLocationProviderClient(context)
    }

    @Provides
    @Singleton
    fun provideLocationRepository(
        @ApplicationContext context: Context,
        fusedLocationProviderClient: FusedLocationProviderClient
    ): LocationRepository {
        return LocationRepositoryImpl(context, fusedLocationProviderClient)
    }
}
