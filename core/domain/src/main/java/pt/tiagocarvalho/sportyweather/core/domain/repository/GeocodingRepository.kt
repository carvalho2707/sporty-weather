package pt.tiagocarvalho.sportyweather.core.domain.repository

import pt.tiagocarvalho.sportyweather.core.model.City

interface GeocodingRepository {
    suspend fun searchCities(query: String): Result<List<City>>
}
