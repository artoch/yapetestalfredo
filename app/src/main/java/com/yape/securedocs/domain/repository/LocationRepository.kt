package com.yape.securedocs.domain.repository

interface LocationRepository {
    suspend fun getCurrentStreetName(): String?
}
