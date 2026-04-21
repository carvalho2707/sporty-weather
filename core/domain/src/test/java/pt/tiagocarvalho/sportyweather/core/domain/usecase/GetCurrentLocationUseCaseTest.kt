package pt.tiagocarvalho.sportyweather.core.domain.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import pt.tiagocarvalho.sportyweather.core.domain.repository.LocationRepository
import pt.tiagocarvalho.sportyweather.core.model.Coordinates
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetCurrentLocationUseCaseTest {

    private val repository: LocationRepository = mockk()
    private val useCase = GetCurrentLocationUseCase(repository)

    @Test
    fun `invoke delegates to repository and returns coordinates`() = runTest {
        val coords = Coordinates(41.15, -8.61)
        coEvery { repository.getCurrentLocation() } returns Result.success(coords)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals(coords, result.getOrThrow())
        coVerify(exactly = 1) { repository.getCurrentLocation() }
    }

    @Test
    fun `invoke propagates repository failure`() = runTest {
        val error = IllegalStateException("no location")
        coEvery { repository.getCurrentLocation() } returns Result.failure(error)

        val result = useCase()

        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())
    }
}
