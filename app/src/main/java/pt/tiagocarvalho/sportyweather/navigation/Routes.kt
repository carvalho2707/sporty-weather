package pt.tiagocarvalho.sportyweather.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class Weather(
    val cityName: String? = null,
    val cityCountry: String? = null,
    val cityAdmin1: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
) : NavKey

@Serializable
data object Search : NavKey
