package pt.tiagocarvalho.sportyweather.feature.search

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import pt.tiagocarvalho.sportyweather.core.domain.usecase.SearchCitiesUseCase
import pt.tiagocarvalho.sportyweather.core.model.City
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(dispatcher)

    private val searchCitiesUseCase: SearchCitiesUseCase = mockk()

    @Test
    fun `initial state is empty`() = runTest(dispatcher) {
        val viewModel = SearchViewModel(searchCitiesUseCase)

        assertEquals(SearchUiState(), viewModel.uiState.value)
    }

    @Test
    fun `onQueryChange updates query in state immediately`() = runTest(dispatcher) {
        val viewModel = SearchViewModel(searchCitiesUseCase)

        viewModel.onQueryChange("li")

        assertEquals("li", viewModel.uiState.value.query)
    }

    @Test
    fun `query shorter than MIN_QUERY_LENGTH clears results and does not call use case`() =
        runTest(dispatcher) {
            val viewModel = SearchViewModel(searchCitiesUseCase)

            viewModel.onQueryChange("li")
            advanceUntilIdle()

            assertEquals(emptyList(), viewModel.uiState.value.results)
            assertEquals(false, viewModel.uiState.value.isLoading)
            coVerify(exactly = 0) { searchCitiesUseCase(any()) }
        }

    @Test
    fun `debounces rapid query changes and only searches last value`() = runTest(dispatcher) {
        coEvery { searchCitiesUseCase("porto") } returns Result.success(
            listOf(City("Porto", "Portugal", 41.15, -8.61)),
        )
        val viewModel = SearchViewModel(searchCitiesUseCase)

        viewModel.onQueryChange("por")
        advanceTimeBy(100)
        viewModel.onQueryChange("port")
        advanceTimeBy(100)
        viewModel.onQueryChange("porto")
        advanceUntilIdle()

        coVerify(exactly = 1) { searchCitiesUseCase("porto") }
        coVerify(exactly = 0) { searchCitiesUseCase("por") }
        coVerify(exactly = 0) { searchCitiesUseCase("port") }
    }

    @Test
    fun `successful search populates results and clears loading`() = runTest(dispatcher) {
        val cities = listOf(City("Porto", "Portugal", 41.15, -8.61))
        coEvery { searchCitiesUseCase("porto") } returns Result.success(cities)
        val viewModel = SearchViewModel(searchCitiesUseCase)

        viewModel.onQueryChange("porto")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(cities, state.results)
        assertEquals(false, state.isLoading)
        assertEquals(null, state.error)
    }

    @Test
    fun `failed search populates error message`() = runTest(dispatcher) {
        coEvery { searchCitiesUseCase("porto") } returns Result.failure(RuntimeException("boom"))
        val viewModel = SearchViewModel(searchCitiesUseCase)

        viewModel.onQueryChange("porto")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertEquals("boom", state.error)
    }

    @Test
    fun `failed search with null message falls back to default error`() = runTest(dispatcher) {
        coEvery { searchCitiesUseCase(any()) } returns Result.failure(RuntimeException())
        val viewModel = SearchViewModel(searchCitiesUseCase)

        viewModel.onQueryChange("porto")
        advanceUntilIdle()

        assertEquals("Search failed", viewModel.uiState.value.error)
    }

    @Test
    fun `onCitySelected emits NavigateBackWithCity effect`() = runTest(dispatcher) {
        val viewModel = SearchViewModel(searchCitiesUseCase)
        val city = City("Porto", "Portugal", 41.15, -8.61)

        viewModel.effects.test {
            viewModel.onCitySelected(city)
            val effect = awaitItem()
            assertTrue(effect is SearchEffect.NavigateBackWithCity)
            assertEquals(city, effect.city)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
