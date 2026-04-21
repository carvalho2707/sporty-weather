package pt.tiagocarvalho.sportyweather.feature.weather

import pt.tiagocarvalho.sportyweather.core.model.CurrentWeather
import pt.tiagocarvalho.sportyweather.core.model.DailyForecast

data class WeatherUiState(
    val cityName: String = "",
    val currentWeather: CurrentWeather? = null,
    val dailyForecast: List<DailyForecast> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val locationError: LocationError? = null,
)

enum class LocationError {
    PermissionDenied,
    PermissionPermanentlyDenied,
    Unavailable,
}
