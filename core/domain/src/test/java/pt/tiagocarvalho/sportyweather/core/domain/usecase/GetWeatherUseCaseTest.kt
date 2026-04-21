package pt.tiagocarvalho.sportyweather.core.domain.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import pt.tiagocarvalho.sportyweather.core.domain.repository.WeatherRepository
import pt.tiagocarvalho.sportyweather.core.model.Coordinates
import pt.tiagocarvalho.sportyweather.core.model.CurrentWeather
import pt.tiagocarvalho.sportyweather.core.model.WeatherInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetWeatherUseCaseTest {

    private val repository: WeatherRepository = mockk()
    private val useCase = GetWeatherUseCase(repository)

    @Test
    fun `invoke delegates to repository with same coordinates`() = runTest {
        val coords = Coordinates(41.15, -8.61)
        val info = WeatherInfo(
            current = CurrentWeather(20.0, 19.0, 55, 0, 3.0),
            daily = emptyList(),
        )
        coEvery { repository.getWeather(coords) } returns Result.success(info)

        val result = useCase(coords)

        assertTrue(result.isSuccess)
        assertEquals(info, result.getOrThrow())
        coVerify(exactly = 1) { repository.getWeather(coords) }
    }

    @Test
    fun `invoke propagates repository failure`() = runTest {
        val error = IllegalStateException("boom")
        coEvery { repository.getWeather(any()) } returns Result.failure(error)

        val result = useCase(Coordinates(0.0, 0.0))

        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())
    }
}
