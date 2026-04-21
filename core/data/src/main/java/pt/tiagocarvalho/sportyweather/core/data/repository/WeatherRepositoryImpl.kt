package pt.tiagocarvalho.sportyweather.core.data.repository

import pt.tiagocarvalho.sportyweather.core.data.mapper.toDomain
import pt.tiagocarvalho.sportyweather.core.domain.repository.WeatherRepository
import pt.tiagocarvalho.sportyweather.core.model.Coordinates
import pt.tiagocarvalho.sportyweather.core.model.WeatherInfo
import pt.tiagocarvalho.sportyweather.core.network.api.WeatherApiService

class WeatherRepositoryImpl(
    private val weatherApiService: WeatherApiService,
) : WeatherRepository {

    override suspend fun getWeather(coordinates: Coordinates): Result<WeatherInfo> =
        runCatching {
            weatherApiService.getWeather(coordinates.latitude, coordinates.longitude).toDomain()
        }
}
