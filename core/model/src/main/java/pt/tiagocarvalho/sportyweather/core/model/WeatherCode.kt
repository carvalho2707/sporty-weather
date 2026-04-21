package pt.tiagocarvalho.sportyweather.core.model

enum class WeatherCode(val code: Int, val description: String) {
    ClearSky(0, "Clear sky"),
    MainlyClear(1, "Mainly clear"),
    PartlyCloudy(2, "Partly cloudy"),
    Overcast(3, "Overcast"),
    Fog(45, "Fog"),
    DepositingRimeFog(48, "Depositing rime fog"),
    DrizzleLight(51, "Light drizzle"),
    DrizzleModerate(53, "Moderate drizzle"),
    DrizzleDense(55, "Dense drizzle"),
    FreezingDrizzleLight(56, "Light freezing drizzle"),
    FreezingDrizzleDense(57, "Dense freezing drizzle"),
    RainSlight(61, "Slight rain"),
    RainModerate(63, "Moderate rain"),
    RainHeavy(65, "Heavy rain"),
    FreezingRainLight(66, "Light freezing rain"),
    FreezingRainHeavy(67, "Heavy freezing rain"),
    SnowSlight(71, "Slight snowfall"),
    SnowModerate(73, "Moderate snowfall"),
    SnowHeavy(75, "Heavy snowfall"),
    SnowGrains(77, "Snow grains"),
    ShowersLight(80, "Slight rain showers"),
    ShowersModerate(81, "Moderate rain showers"),
    ShowersViolent(82, "Violent rain showers"),
    SnowShowersLight(85, "Slight snow showers"),
    SnowShowersHeavy(86, "Heavy snow showers"),
    Thunderstorm(95, "Thunderstorm"),
    ThunderstormHailLight(96, "Thunderstorm with slight hail"),
    ThunderstormHailHeavy(99, "Thunderstorm with heavy hail"),
    Unknown(-1, "Unknown");

    companion object {
        private val codeMap = entries.associateBy { it.code }

        fun fromCode(code: Int): WeatherCode = codeMap[code] ?: Unknown
    }
}
