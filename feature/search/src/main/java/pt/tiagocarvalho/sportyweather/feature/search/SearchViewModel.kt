package pt.tiagocarvalho.sportyweather.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import pt.tiagocarvalho.sportyweather.core.domain.usecase.SearchCitiesUseCase
import pt.tiagocarvalho.sportyweather.core.model.City

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val searchCitiesUseCase: SearchCitiesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<SearchEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<SearchEffect> = _effects.asSharedFlow()

    private val queryFlow = MutableStateFlow("")

    init {
        queryFlow
            .debounce(DEBOUNCE_MILLIS)
            .distinctUntilChanged()
            .onEach { query -> performSearch(query) }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        queryFlow.value = query
    }

    fun onCitySelected(city: City) {
        _effects.tryEmit(SearchEffect.NavigateBackWithCity(city))
    }

    private suspend fun performSearch(query: String) {
        if (query.length < MIN_QUERY_LENGTH) {
            _uiState.update {
                it.copy(
                    results = emptyList(),
                    isLoading = false,
                    error = null
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        searchCitiesUseCase(query).fold(
            onSuccess = { cities ->
                _uiState.update { it.copy(
                    results = cities,
                    isLoading = false,
                    error = null
                ) }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Search failed",
                    )
                }
            },
        )
    }

    companion object{
        private const val DEBOUNCE_MILLIS = 300L
        private const val MIN_QUERY_LENGTH = 3
    }
}
