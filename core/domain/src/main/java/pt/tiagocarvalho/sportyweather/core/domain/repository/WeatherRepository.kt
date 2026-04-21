package pt.tiagocarvalho.sportyweather.core.domain.repository

import pt.tiagocarvalho.sportyweather.core.model.Coordinates
import pt.tiagocarvalho.sportyweather.core.model.WeatherInfo

interface WeatherRepository {
    suspend fun getWeather(coordinates: Coordinates): Result<WeatherInfo>
}
