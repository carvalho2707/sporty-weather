package pt.tiagocarvalho.sportyweather.core.network.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import pt.tiagocarvalho.sportyweather.core.network.model.WeatherResponseDto

private const val WeatherBaseUrl = "https://api.open-meteo.com"
private const val CurrentParams =
    "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m"
private const val DailyParams = "weather_code,temperature_2m_max,temperature_2m_min," +
    "apparent_temperature_max,apparent_temperature_min,precipitation_sum"

class WeatherApiService(private val client: HttpClient) {

    suspend fun getWeather(latitude: Double, longitude: Double): WeatherResponseDto =
        client.get("$WeatherBaseUrl/v1/forecast") {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("current", CurrentParams)
            parameter("daily", DailyParams)
            parameter("timezone", "auto")
        }.body()
}
