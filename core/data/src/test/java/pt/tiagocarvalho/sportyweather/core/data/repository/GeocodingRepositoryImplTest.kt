package pt.tiagocarvalho.sportyweather.core.data.repository

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import pt.tiagocarvalho.sportyweather.core.network.api.GeocodingApiService
import pt.tiagocarvalho.sportyweather.core.network.model.GeocodingResponseDto
import pt.tiagocarvalho.sportyweather.core.network.model.GeocodingResultDto
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GeocodingRepositoryImplTest {

    private val apiService: GeocodingApiService = mockk()
    private val repository = GeocodingRepositoryImpl(apiService)

    @Test
    fun `searchCities returns mapped domain cities`() = runTest {
        coEvery { apiService.searchCities("porto") } returns GeocodingResponseDto(
            results = listOf(
                GeocodingResultDto(
                    name = "Porto",
                    latitude = 41.15,
                    longitude = -8.61,
                    country = "Portugal",
                    admin1 = "Porto District",
                ),
            ),
        )

        val result = repository.searchCities("porto")

        assertTrue(result.isSuccess)
        val cities = result.getOrThrow()
        assertEquals(1, cities.size)
        assertEquals("Porto", cities.first().name)
        assertEquals("Portugal", cities.first().country)
    }

    @Test
    fun `searchCities returns empty list when API response has null results`() = runTest {
        coEvery { apiService.searchCities(any()) } returns GeocodingResponseDto(results = null)

        val result = repository.searchCities("xyz")

        assertTrue(result.isSuccess)
        assertEquals(emptyList(), result.getOrThrow())
    }

    @Test
    fun `searchCities wraps network exceptions into Result failure`() = runTest {
        val boom = IOException("timeout")
        coEvery { apiService.searchCities(any()) } throws boom

        val result = repository.searchCities("porto")

        assertTrue(result.isFailure)
        assertEquals(boom, result.exceptionOrNull())
    }
}
