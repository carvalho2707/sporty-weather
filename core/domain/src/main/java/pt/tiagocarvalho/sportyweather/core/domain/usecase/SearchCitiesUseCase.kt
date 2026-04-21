package pt.tiagocarvalho.sportyweather.core.domain.usecase

import pt.tiagocarvalho.sportyweather.core.domain.repository.GeocodingRepository
import pt.tiagocarvalho.sportyweather.core.model.City

class SearchCitiesUseCase(private val repository: GeocodingRepository) {
    suspend operator fun invoke(query: String): Result<List<City>> {
        if (query.isBlank()) return Result.success(emptyList())
        return repository.searchCities(query)
    }
}
