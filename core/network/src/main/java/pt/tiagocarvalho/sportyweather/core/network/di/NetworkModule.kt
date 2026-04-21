package pt.tiagocarvalho.sportyweather.core.network.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import pt.tiagocarvalho.sportyweather.core.network.api.GeocodingApiService
import pt.tiagocarvalho.sportyweather.core.network.api.WeatherApiService

val networkModule = module {
    single {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                    },
                )
            }
            install(Logging) {
                level = LogLevel.BODY
            }
        }
    }

    single { WeatherApiService(get()) }
    single { GeocodingApiService(get()) }
}
