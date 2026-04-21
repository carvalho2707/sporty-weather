package pt.tiagocarvalho.sportyweather.feature.weather

import app.cash.turbine.test
import io.mockk.Called
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.Rule
import pt.tiagocarvalho.sportyweather.core.domain.usecase.GetCurrentLocationUseCase
import pt.tiagocarvalho.sportyweather.core.domain.usecase.GetWeatherUseCase
import pt.tiagocarvalho.sportyweather.core.model.City
import pt.tiagocarvalho.sportyweather.core.model.Coordinates
import pt.tiagocarvalho.sportyweather.core.model.CurrentWeather
import pt.tiagocarvalho.sportyweather.core.model.DailyForecast
import pt.tiagocarvalho.sportyweather.core.model.WeatherInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(dispatcher)

    private val getWeather: GetWeatherUseCase = mockk()
    private val getCurrentLocation: GetCurrentLocationUseCase = mockk()

    private val sampleWeather = WeatherInfo(
        current = CurrentWeather(20.0, 19.0, 60, 1, 3.0),
        daily = listOf(
            DailyForecast(
                date = LocalDate.parse("2026-04-20"),
                weatherCode = 1,
                temperatureMax = 22.0,
                temperatureMin = 12.0,
                apparentTemperatureMax = 21.0,
                apparentTemperatureMin = 11.0,
                precipitationSum = 0.0,
            ),
        ),
    )

    private fun viewModel() = WeatherViewModel(getWeather, getCurrentLocation)

    @Test
    fun `onStart does nothing when permission is missing`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onStart(hasLocationPermission = false)
        advanceUntilIdle()

        coVerify { getCurrentLocation wasNot Called }
        coVerify { getWeather wasNot Called }
        assertEquals(WeatherUiState(), viewModel.uiState.value)
    }

    @Test
    fun `onStart loads weather once when permission granted`() = runTest(dispatcher) {
        val coords = Coordinates(41.15, -8.61)
        coEvery { getCurrentLocation() } returns Result.success(coords)
        coEvery { getWeather(coords) } returns Result.success(sampleWeather)
        val viewModel = viewModel()

        viewModel.onStart(hasLocationPermission = true)
        advanceUntilIdle()
        viewModel.onStart(hasLocationPermission = true)
        advanceUntilIdle()

        coVerify(exactly = 1) { getCurrentLocation() }
        coVerify(exactly = 1) { getWeather(coords) }
        val state = viewModel.uiState.value
        assertEquals("Current Location", state.cityName)
        assertEquals(sampleWeather.current, state.currentWeather)
        assertEquals(sampleWeather.daily, state.dailyForecast)
        assertEquals(false, state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `location failure sets Unavailable locationError`() = runTest(dispatcher) {
        coEvery { getCurrentLocation() } returns Result.failure(RuntimeException("no fix"))
        val viewModel = viewModel()

        viewModel.onStart(hasLocationPermission = true)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(LocationError.Unavailable, state.locationError)
        assertEquals(false, state.isLoading)
        coVerify { getWeather wasNot Called }
    }

    @Test
    fun `weather failure populates error message`() = runTest(dispatcher) {
        coEvery { getCurrentLocation() } returns Result.success(Coordinates(0.0, 0.0))
        coEvery { getWeather(any()) } returns Result.failure(RuntimeException("offline"))
        val viewModel = viewModel()

        viewModel.onStart(hasLocationPermission = true)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("offline", state.error)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun `weather failure with null message falls back to default error`() = runTest(dispatcher) {
        coEvery { getCurrentLocation() } returns Result.success(Coordinates(0.0, 0.0))
        coEvery { getWeather(any()) } returns Result.failure(RuntimeException())
        val viewModel = viewModel()

        viewModel.onStart(hasLocationPermission = true)
        advanceUntilIdle()

        assertEquals("Failed to load weather data", viewModel.uiState.value.error)
    }

    @Test
    fun `onLocationPermissionResult granted loads weather`() = runTest(dispatcher) {
        val coords = Coordinates(1.0, 2.0)
        coEvery { getCurrentLocation() } returns Result.success(coords)
        coEvery { getWeather(coords) } returns Result.success(sampleWeather)
        val viewModel = viewModel()

        viewModel.onLocationPermissionResult(granted = true, shouldShowRationale = false)
        advanceUntilIdle()

        coVerify(exactly = 1) { getWeather(coords) }
        assertNull(viewModel.uiState.value.locationError)
    }

    @Test
    fun `onLocationPermissionResult denied with rationale sets PermissionDenied`() =
        runTest(dispatcher) {
            val viewModel = viewModel()

            viewModel.onLocationPermissionResult(granted = false, shouldShowRationale = true)
            advanceUntilIdle()

            assertEquals(LocationError.PermissionDenied, viewModel.uiState.value.locationError)
        }

    @Test
    fun `onLocationPermissionResult denied without rationale sets PermissionPermanentlyDenied`() =
        runTest(dispatcher) {
            val viewModel = viewModel()

            viewModel.onLocationPermissionResult(granted = false, shouldShowRationale = false)
            advanceUntilIdle()

            assertEquals(
                LocationError.PermissionPermanentlyDenied,
                viewModel.uiState.value.locationError,
            )
        }

    @Test
    fun `loadWeatherForCity uses city admin1 for display name when present`() =
        runTest(dispatcher) {
            coEvery { getWeather(Coordinates(41.15, -8.61)) } returns Result.success(sampleWeather)
            val viewModel = viewModel()

            viewModel.loadWeatherForCity(
                City("Porto", "Portugal", 41.15, -8.61, admin1 = "Porto District"),
            )
            advanceUntilIdle()

            assertEquals("Porto, Porto District", viewModel.uiState.value.cityName)
            coVerify { getCurrentLocation wasNot Called }
        }

    @Test
    fun `loadWeatherForCity falls back to country when admin1 is null`() = runTest(dispatcher) {
        coEvery { getWeather(any()) } returns Result.success(sampleWeather)
        val viewModel = viewModel()

        viewModel.loadWeatherForCity(City("Lisbon", "Portugal", 38.7, -9.1, admin1 = null))
        advanceUntilIdle()

        assertEquals("Lisbon, Portugal", viewModel.uiState.value.cityName)
    }

    @Test
    fun `refresh reuses last coordinates instead of asking for location`() = runTest(dispatcher) {
        val coords = Coordinates(41.15, -8.61)
        coEvery { getWeather(coords) } returns Result.success(sampleWeather)
        val viewModel = viewModel()

        viewModel.loadWeatherForCity(City("Porto", "Portugal", 41.15, -8.61))
        advanceUntilIdle()

        viewModel.refresh()
        advanceUntilIdle()

        coVerify(exactly = 2) { getWeather(coords) }
        coVerify { getCurrentLocation wasNot Called }
    }

    @Test
    fun `refresh falls back to current location when no coords yet`() = runTest(dispatcher) {
        val coords = Coordinates(5.0, 6.0)
        coEvery { getCurrentLocation() } returns Result.success(coords)
        coEvery { getWeather(coords) } returns Result.success(sampleWeather)
        val viewModel = viewModel()

        viewModel.refresh()
        advanceUntilIdle()

        coVerify(exactly = 1) { getCurrentLocation() }
        coVerify(exactly = 1) { getWeather(coords) }
    }

    @Test
    fun `onSearchClick emits NavigateToSearch effect`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.effects.test {
            viewModel.onSearchClick()
            assertEquals(WeatherEffect.NavigateToSearch, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
