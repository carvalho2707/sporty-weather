package pt.tiagocarvalho.sportyweather.core.data.repository

import pt.tiagocarvalho.sportyweather.core.domain.repository.GeocodingRepository
import pt.tiagocarvalho.sportyweather.core.model.City
import pt.tiagocarvalho.sportyweather.core.network.api.GeocodingApiService
import pt.tiagocarvalho.sportyweather.core.data.mapper.toDomain

class GeocodingRepositoryImpl(
    private val geocodingApiService: GeocodingApiService,
) : GeocodingRepository {

    override suspend fun searchCities(query: String): Result<List<City>> =
        runCatching {
            geocodingApiService.searchCities(query)
                .results
                ?.map { it.toDomain() }
                .orEmpty()
        }
}
