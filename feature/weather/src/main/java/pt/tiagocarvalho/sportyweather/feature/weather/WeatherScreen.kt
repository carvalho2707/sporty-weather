package pt.tiagocarvalho.sportyweather.feature.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Air
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import pt.tiagocarvalho.sportyweather.core.designsystem.component.ErrorMessage
import pt.tiagocarvalho.sportyweather.core.designsystem.component.LoadingIndicator
import pt.tiagocarvalho.sportyweather.core.designsystem.component.WeatherIcon
import pt.tiagocarvalho.sportyweather.core.designsystem.theme.SportyWeatherTheme
import pt.tiagocarvalho.sportyweather.core.model.CurrentWeather
import pt.tiagocarvalho.sportyweather.core.model.DailyForecast
import pt.tiagocarvalho.sportyweather.core.model.WeatherCode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    uiState: WeatherUiState,
    onSearchClick: () -> Unit,
    onRefresh: () -> Unit,
    onRequestLocationPermission: () -> Unit = {},
    onOpenAppSettings: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = uiState.cityName.ifEmpty { stringResource(R.string.weather_title) },
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.weather_search_city),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        when {
            uiState.locationError != null && uiState.currentWeather == null -> {
                LocationErrorState(
                    error = uiState.locationError,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onOpenAppSettings = onOpenAppSettings,
                    onRetry = onRefresh,
                    onSearchClick = onSearchClick,
                    modifier = Modifier.padding(paddingValues),
                )
            }
            uiState.isLoading && uiState.currentWeather == null -> {
                LoadingIndicator(modifier = Modifier.padding(paddingValues))
            }
            uiState.error != null && uiState.currentWeather == null -> {
                ErrorMessage(
                    message = uiState.error,
                    onRetry = onRefresh,
                    modifier = Modifier.padding(paddingValues),
                )
            }
            else -> {
                PullToRefreshBox(
                    isRefreshing = uiState.isLoading,
                    onRefresh = onRefresh,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        uiState.currentWeather?.let { current ->
                            item {
                                CurrentWeatherCard(current)
                            }
                        }

                        if (uiState.dailyForecast.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.weather_forecast_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(top = 8.dp),
                                )
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        uiState.dailyForecast.forEachIndexed { index, forecast ->
                                            DailyForecastRow(forecast)
                                            if (index < uiState.dailyForecast.lastIndex) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(vertical = 8.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationErrorState(
    error: LocationError,
    onRequestLocationPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRetry: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (titleRes, messageRes) = when (error) {
        LocationError.PermissionDenied -> R.string.weather_location_permission_denied_title to
            R.string.weather_location_permission_denied_message
        LocationError.PermissionPermanentlyDenied -> R.string.weather_location_permission_denied_title to
            R.string.weather_location_permanently_denied_message
        LocationError.Unavailable -> R.string.weather_location_unavailable_title to
            R.string.weather_location_unavailable_message
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        when (error) {
            LocationError.PermissionDenied -> Button(onClick = onRequestLocationPermission) {
                Text(stringResource(R.string.weather_location_grant_action))
            }
            LocationError.PermissionPermanentlyDenied -> Button(onClick = onOpenAppSettings) {
                Text(stringResource(R.string.weather_location_settings_action))
            }
            LocationError.Unavailable -> Button(onClick = onRetry) {
                Text(stringResource(R.string.weather_location_retry_action))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onSearchClick) {
            Text(stringResource(R.string.weather_location_search_action))
        }
    }
}

@Composable
private fun CurrentWeatherCard(current: CurrentWeather) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WeatherIcon(
                weatherCode = current.weatherCode,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.weather_temperature_celsius, current.temperature),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            Text(
                text = WeatherCode.fromCode(current.weatherCode).description,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                WeatherDetailItem(
                    icon = Icons.Filled.Thermostat,
                    label = stringResource(R.string.weather_feels_like),
                    value = stringResource(R.string.weather_temperature_celsius, current.apparentTemperature),
                )
                WeatherDetailItem(
                    icon = Icons.Filled.WaterDrop,
                    label = stringResource(R.string.weather_humidity),
                    value = stringResource(R.string.weather_humidity_value, current.humidity),
                )
                WeatherDetailItem(
                    icon = Icons.Filled.Air,
                    label = stringResource(R.string.weather_wind),
                    value = stringResource(R.string.weather_wind_value, current.windSpeed.toInt()),
                )
            }
        }
    }
}

@Composable
private fun WeatherDetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun DailyForecastRow(forecast: DailyForecast) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = forecast.date.dayOfWeekName(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )

        WeatherIcon(
            weatherCode = forecast.weatherCode,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.weather_temperature_short, forecast.temperatureMin),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.width(56.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.weather_temperature_short, forecast.temperatureMax),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.width(56.dp),
        )
    }
}

@Composable
private fun LocalDate.dayOfWeekName(): String = when (dayOfWeek) {
    DayOfWeek.MONDAY -> stringResource(R.string.day_monday)
    DayOfWeek.TUESDAY -> stringResource(R.string.day_tuesday)
    DayOfWeek.WEDNESDAY -> stringResource(R.string.day_wednesday)
    DayOfWeek.THURSDAY -> stringResource(R.string.day_thursday)
    DayOfWeek.FRIDAY -> stringResource(R.string.day_friday)
    DayOfWeek.SATURDAY -> stringResource(R.string.day_saturday)
    DayOfWeek.SUNDAY -> stringResource(R.string.day_sunday)
}

private val previewCurrentWeather = CurrentWeather(
    temperature = 21.4,
    apparentTemperature = 19.8,
    humidity = 62,
    weatherCode = 2,
    windSpeed = 12.3,
)

private val previewForecast = listOf(
    DailyForecast(LocalDate(2026, 4, 20), 1, 22.0, 14.0, 21.0, 13.0, 0.0),
    DailyForecast(LocalDate(2026, 4, 21), 2, 23.0, 15.0, 22.0, 14.0, 0.2),
    DailyForecast(LocalDate(2026, 4, 22), 3, 20.0, 13.0, 19.0, 12.0, 1.1),
    DailyForecast(LocalDate(2026, 4, 23), 61, 18.0, 12.0, 17.0, 11.0, 4.5),
    DailyForecast(LocalDate(2026, 4, 24), 80, 19.0, 13.0, 18.0, 12.0, 2.0),
    DailyForecast(LocalDate(2026, 4, 25), 0, 24.0, 16.0, 23.0, 15.0, 0.0),
    DailyForecast(LocalDate(2026, 4, 26), 1, 25.0, 17.0, 24.0, 16.0, 0.0),
)

@Preview(showBackground = true)
@Composable
private fun WeatherScreenPreview() {
    SportyWeatherTheme {
        WeatherScreen(
            uiState = WeatherUiState(
                cityName = "Lisbon",
                currentWeather = previewCurrentWeather,
                dailyForecast = previewForecast,
                isLoading = false,
            ),
            onSearchClick = {},
            onRefresh = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherScreenLoadingPreview() {
    SportyWeatherTheme {
        WeatherScreen(
            uiState = WeatherUiState(isLoading = true),
            onSearchClick = {},
            onRefresh = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherScreenErrorPreview() {
    SportyWeatherTheme {
        WeatherScreen(
            uiState = WeatherUiState(
                isLoading = false,
                error = "Unable to load weather",
            ),
            onSearchClick = {},
            onRefresh = {},
        )
    }
}

@Preview(showBackground = true, name = "Location permission denied")
@Composable
private fun WeatherScreenLocationDeniedPreview() {
    SportyWeatherTheme {
        WeatherScreen(
            uiState = WeatherUiState(locationError = LocationError.PermissionDenied),
            onSearchClick = {},
            onRefresh = {},
        )
    }
}

@Preview(showBackground = true, name = "Location permanently denied")
@Composable
private fun WeatherScreenLocationPermanentlyDeniedPreview() {
    SportyWeatherTheme {
        WeatherScreen(
            uiState = WeatherUiState(locationError = LocationError.PermissionPermanentlyDenied),
            onSearchClick = {},
            onRefresh = {},
        )
    }
}

@Preview(showBackground = true, name = "Location unavailable")
@Composable
private fun WeatherScreenLocationUnavailablePreview() {
    SportyWeatherTheme {
        WeatherScreen(
            uiState = WeatherUiState(locationError = LocationError.Unavailable),
            onSearchClick = {},
            onRefresh = {},
        )
    }
}
