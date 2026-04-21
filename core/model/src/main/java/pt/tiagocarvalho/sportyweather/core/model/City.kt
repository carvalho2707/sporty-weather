package pt.tiagocarvalho.sportyweather.core.model

data class City(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val admin1: String? = null,
)
