package pt.tiagocarvalho.sportyweather.core.model

import kotlinx.datetime.LocalDate

data class DailyForecast(
    val date: LocalDate,
    val weatherCode: Int,
    val temperatureMax: Double,
    val temperatureMin: Double,
    val apparentTemperatureMax: Double,
    val apparentTemperatureMin: Double,
    val precipitationSum: Double,
)
