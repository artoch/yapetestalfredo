package com.yape.securedocs.domain.usecase
import com.yape.securedocs.domain.repository.LocationRepository
import javax.inject.Inject
class GetLocationUseCase @Inject constructor(private val repository: LocationRepository) {
    suspend operator fun invoke(): String? = repository.getCurrentStreetName()
}
