package pt.tiagocarvalho.sportyweather.core.data.repository

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import pt.tiagocarvalho.sportyweather.core.model.Coordinates
import pt.tiagocarvalho.sportyweather.core.network.api.WeatherApiService
import pt.tiagocarvalho.sportyweather.core.network.model.CurrentDto
import pt.tiagocarvalho.sportyweather.core.network.model.DailyDto
import pt.tiagocarvalho.sportyweather.core.network.model.WeatherResponseDto
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WeatherRepositoryImplTest {

    private val apiService: WeatherApiService = mockk()
    private val repository = WeatherRepositoryImpl(apiService)

    @Test
    fun `getWeather returns success with mapped domain model`() = runTest {
        coEvery { apiService.getWeather(41.15, -8.61) } returns sampleResponse

        val result = repository.getWeather(Coordinates(41.15, -8.61))

        assertTrue(result.isSuccess)
        val info = result.getOrThrow()
        assertEquals(20.5, info.current.temperature)
        assertEquals(1, info.daily.size)
        coVerify(exactly = 1) { apiService.getWeather(41.15, -8.61) }
    }

    @Test
    fun `getWeather wraps network exceptions into Result failure`() = runTest {
        val boom = IOException("no connection")
        coEvery { apiService.getWeather(any(), any()) } throws boom

        val result = repository.getWeather(Coordinates(0.0, 0.0))

        assertTrue(result.isFailure)
        assertEquals(boom, result.exceptionOrNull())
    }

    private val sampleResponse = WeatherResponseDto(
        current = CurrentDto(
            temperature = 20.5,
            humidity = 60,
            apparentTemperature = 19.0,
            weatherCode = 0,
            windSpeed = 3.0,
        ),
        daily = DailyDto(
            time = listOf("2026-04-20"),
            weatherCode = listOf(0),
            temperatureMax = listOf(22.0),
            temperatureMin = listOf(12.0),
            apparentTemperatureMax = listOf(21.0),
            apparentTemperatureMin = listOf(11.0),
            precipitationSum = listOf(0.0),
        ),
    )
}
