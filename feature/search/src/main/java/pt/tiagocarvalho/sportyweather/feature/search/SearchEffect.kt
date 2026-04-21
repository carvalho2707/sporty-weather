package pt.tiagocarvalho.sportyweather.feature.search

import pt.tiagocarvalho.sportyweather.core.model.City

sealed interface SearchEffect {
    data class NavigateBackWithCity(val city: City) : SearchEffect
}
