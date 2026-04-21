package pt.tiagocarvalho.sportyweather.core.domain.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import pt.tiagocarvalho.sportyweather.core.domain.repository.GeocodingRepository
import pt.tiagocarvalho.sportyweather.core.model.City
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchCitiesUseCaseTest {

    private val repository: GeocodingRepository = mockk()
    private val useCase = SearchCitiesUseCase(repository)

    @Test
    fun `invoke returns empty success without hitting repository when query is blank`() = runTest {
        val result = useCase("   ")

        assertTrue(result.isSuccess)
        assertEquals(emptyList(), result.getOrThrow())
        coVerify(exactly = 0) { repository.searchCities(any()) }
    }

    @Test
    fun `invoke delegates to repository for non-blank query`() = runTest {
        val cities = listOf(City("Porto", "Portugal", 41.15, -8.61))
        coEvery { repository.searchCities("porto") } returns Result.success(cities)

        val result = useCase("porto")

        assertTrue(result.isSuccess)
        assertEquals(cities, result.getOrThrow())
    }

    @Test
    fun `invoke propagates repository failure`() = runTest {
        val error = RuntimeException("boom")
        coEvery { repository.searchCities(any()) } returns Result.failure(error)

        val result = useCase("porto")

        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())
    }
}
