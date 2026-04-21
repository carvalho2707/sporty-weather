package pt.tiagocarvalho.sportyweather.core.data.mapper

import kotlinx.datetime.LocalDate
import pt.tiagocarvalho.sportyweather.core.model.City
import pt.tiagocarvalho.sportyweather.core.model.CurrentWeather
import pt.tiagocarvalho.sportyweather.core.model.DailyForecast
import pt.tiagocarvalho.sportyweather.core.model.WeatherInfo
import pt.tiagocarvalho.sportyweather.core.network.model.GeocodingResultDto
import pt.tiagocarvalho.sportyweather.core.network.model.WeatherResponseDto

fun WeatherResponseDto.toDomain(): WeatherInfo {
    val currentWeather = CurrentWeather(
        temperature = current.temperature,
        apparentTemperature = current.apparentTemperature,
        humidity = current.humidity,
        weatherCode = current.weatherCode,
        windSpeed = current.windSpeed,
    )

    val dailyForecasts = daily.time.indices.map { i ->
        DailyForecast(
            date = LocalDate.parse(daily.time[i]),
            weatherCode = daily.weatherCode[i],
            temperatureMax = daily.temperatureMax[i],
            temperatureMin = daily.temperatureMin[i],
            apparentTemperatureMax = daily.apparentTemperatureMax[i],
            apparentTemperatureMin = daily.apparentTemperatureMin[i],
            precipitationSum = daily.precipitationSum[i],
        )
    }

    return WeatherInfo(
        current = currentWeather,
        daily = dailyForecasts,
    )
}

fun GeocodingResultDto.toDomain(): City = City(
    name = name,
    country = country.orEmpty(),
    latitude = latitude,
    longitude = longitude,
    admin1 = admin1,
)
