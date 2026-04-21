package pt.tiagocarvalho.sportyweather.core.domain.usecase

import pt.tiagocarvalho.sportyweather.core.domain.repository.LocationRepository
import pt.tiagocarvalho.sportyweather.core.model.Coordinates

class GetCurrentLocationUseCase(private val repository: LocationRepository) {
    suspend operator fun invoke(): Result<Coordinates> =
        repository.getCurrentLocation()
}
