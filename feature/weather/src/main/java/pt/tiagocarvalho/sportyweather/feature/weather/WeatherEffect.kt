package pt.tiagocarvalho.sportyweather.feature.weather

sealed interface WeatherEffect {
    data object NavigateToSearch : WeatherEffect
}
