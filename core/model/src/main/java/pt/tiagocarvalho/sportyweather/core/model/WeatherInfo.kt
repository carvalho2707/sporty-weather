package pt.tiagocarvalho.sportyweather.core.model

data class WeatherInfo(
    val current: CurrentWeather,
    val daily: List<DailyForecast>,
)
