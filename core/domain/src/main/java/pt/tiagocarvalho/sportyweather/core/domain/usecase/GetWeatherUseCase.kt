package pt.tiagocarvalho.sportyweather.core.domain.usecase

import pt.tiagocarvalho.sportyweather.core.domain.repository.WeatherRepository
import pt.tiagocarvalho.sportyweather.core.model.Coordinates
import pt.tiagocarvalho.sportyweather.core.model.WeatherInfo

class GetWeatherUseCase(private val repository: WeatherRepository) {
    suspend operator fun invoke(coordinates: Coordinates): Result<WeatherInfo> =
        repository.getWeather(coordinates)
}
