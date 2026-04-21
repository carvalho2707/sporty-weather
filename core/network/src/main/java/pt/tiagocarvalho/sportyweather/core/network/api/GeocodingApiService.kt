package pt.tiagocarvalho.sportyweather.core.network.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import pt.tiagocarvalho.sportyweather.core.network.model.GeocodingResponseDto

private const val GeocodingBaseUrl = "https://geocoding-api.open-meteo.com"
private const val DefaultCount = 10

class GeocodingApiService(private val client: HttpClient) {

    suspend fun searchCities(query: String): GeocodingResponseDto =
        client.get("$GeocodingBaseUrl/v1/search") {
            parameter("name", query)
            parameter("count", DefaultCount)
            parameter("language", "en")
        }.body()
}
