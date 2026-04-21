package pt.tiagocarvalho.sportyweather.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import pt.tiagocarvalho.sportyweather.core.model.City
import pt.tiagocarvalho.sportyweather.feature.search.SearchRoute
import pt.tiagocarvalho.sportyweather.feature.weather.WeatherRoute

@Composable
fun SportyWeatherNavHost() {
    val backStack = rememberNavBackStack(Weather())

    NavDisplay(
        backStack = backStack,
        entryProvider = entryProvider {
            entry<Weather> { key ->
                WeatherRoute(
                    onNavigateToSearch = { backStack.add(Search) },
                    initialCity = key.toCity(),
                )
            }

            entry<Search> {
                SearchRoute(
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onCitySelected = { city ->
                        backStack[backStack.lastIndex] = Weather(
                            cityName = city.name,
                            cityCountry = city.country,
                            cityAdmin1 = city.admin1,
                            latitude = city.latitude,
                            longitude = city.longitude,
                        )
                    },
                )
            }
        },
    )
}

private fun Weather.toCity(): City? {
    val lat = latitude ?: return null
    val lon = longitude ?: return null
    return City(
        name = cityName.orEmpty(),
        country = cityCountry.orEmpty(),
        latitude = lat,
        longitude = lon,
        admin1 = cityAdmin1,
    )
}
