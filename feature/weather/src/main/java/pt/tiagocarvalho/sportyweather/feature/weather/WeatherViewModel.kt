package pt.tiagocarvalho.sportyweather.feature.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.tiagocarvalho.sportyweather.core.domain.usecase.GetCurrentLocationUseCase
import pt.tiagocarvalho.sportyweather.core.domain.usecase.GetWeatherUseCase
import pt.tiagocarvalho.sportyweather.core.model.City
import pt.tiagocarvalho.sportyweather.core.model.Coordinates

class WeatherViewModel(
    private val getWeather: GetWeatherUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<WeatherEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<WeatherEffect> = _effects.asSharedFlow()

    private var currentCoords: Coordinates? = null
    private var started = false

    fun onStart(hasLocationPermission: Boolean) {
        if (started) return
        started = true
        if (hasLocationPermission) loadWeatherForCurrentLocation()
    }

    fun onLocationPermissionResult(granted: Boolean, shouldShowRationale: Boolean) {
        if (granted) {
            _uiState.update { it.copy(locationError = null) }
            loadWeatherForCurrentLocation()
        } else {
            val reason = if (shouldShowRationale) {
                LocationError.PermissionDenied
            } else {
                LocationError.PermissionPermanentlyDenied
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    locationError = reason,
                )
            }
        }
    }

    fun loadWeatherForCity(city: City) {
        viewModelScope.launch {
            val coords = Coordinates(city.latitude, city.longitude)
            currentCoords = coords
            val displayName = if (city.admin1 != null) {
                "${city.name}, ${city.admin1}"
            } else {
                "${city.name}, ${city.country}"
            }
            _uiState.update {
                it.copy(
                    cityName = displayName,
                    isLoading = true,
                    error = null,
                    locationError = null,
                )
            }
            fetchWeather(coords)
        }
    }

    fun refresh() {
        val coords = currentCoords
        if (coords != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null) }
                fetchWeather(coords)
            }
        } else {
            loadWeatherForCurrentLocation()
        }
    }

    fun onSearchClick() {
        _effects.tryEmit(WeatherEffect.NavigateToSearch)
    }

    private fun loadWeatherForCurrentLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, locationError = null) }

            getCurrentLocation().fold(
                onSuccess = { coords ->
                    currentCoords = coords
                    _uiState.update { it.copy(cityName = "Current Location") }
                    fetchWeather(coords)
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            locationError = LocationError.Unavailable,
                        )
                    }
                },
            )
        }
    }

    private suspend fun fetchWeather(coordinates: Coordinates) {
        getWeather(coordinates).fold(
            onSuccess = { weatherInfo ->
                _uiState.update {
                    it.copy(
                        currentWeather = weatherInfo.current,
                        dailyForecast = weatherInfo.daily,
                        isLoading = false,
                        error = null,
                    )
                }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to load weather data",
                    )
                }
            },
        )
    }
}
