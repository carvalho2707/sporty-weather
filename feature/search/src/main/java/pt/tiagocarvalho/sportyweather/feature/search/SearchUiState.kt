package pt.tiagocarvalho.sportyweather.feature.search

import pt.tiagocarvalho.sportyweather.core.model.City

data class SearchUiState(
    val query: String = "",
    val results: List<City> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)
