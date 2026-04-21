package pt.tiagocarvalho.sportyweather.core.data.mapper

import kotlinx.datetime.LocalDate
import pt.tiagocarvalho.sportyweather.core.network.model.CurrentDto
import pt.tiagocarvalho.sportyweather.core.network.model.DailyDto
import pt.tiagocarvalho.sportyweather.core.network.model.GeocodingResultDto
import pt.tiagocarvalho.sportyweather.core.network.model.WeatherResponseDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class WeatherMapperTest {

    @Test
    fun `WeatherResponseDto maps current fields into domain CurrentWeather`() {
        val dto = weatherResponseDto()

        val info = dto.toDomain()

        assertEquals(20.5, info.current.temperature)
        assertEquals(19.0, info.current.apparentTemperature)
        assertEquals(65, info.current.humidity)
        assertEquals(1, info.current.weatherCode)
        assertEquals(4.2, info.current.windSpeed)
    }

    @Test
    fun `WeatherResponseDto maps each daily entry by index into DailyForecast`() {
        val dto = weatherResponseDto()

        val daily = dto.toDomain().daily

        assertEquals(2, daily.size)

        assertEquals(LocalDate.parse("2026-04-20"), daily[0].date)
        assertEquals(1, daily[0].weatherCode)
        assertEquals(22.0, daily[0].temperatureMax)
        assertEquals(12.0, daily[0].temperatureMin)
        assertEquals(21.0, daily[0].apparentTemperatureMax)
        assertEquals(11.0, daily[0].apparentTemperatureMin)
        assertEquals(0.0, daily[0].precipitationSum)

        assertEquals(LocalDate.parse("2026-04-21"), daily[1].date)
        assertEquals(61, daily[1].weatherCode)
        assertEquals(18.0, daily[1].temperatureMax)
        assertEquals(10.0, daily[1].temperatureMin)
        assertEquals(17.0, daily[1].apparentTemperatureMax)
        assertEquals(9.0, daily[1].apparentTemperatureMin)
        assertEquals(3.4, daily[1].precipitationSum)
    }

    @Test
    fun `WeatherResponseDto with empty daily arrays yields empty forecast list`() {
        val dto = weatherResponseDto().copy(
            daily = DailyDto(
                time = emptyList(),
                weatherCode = emptyList(),
                temperatureMax = emptyList(),
                temperatureMin = emptyList(),
                apparentTemperatureMax = emptyList(),
                apparentTemperatureMin = emptyList(),
                precipitationSum = emptyList(),
            ),
        )

        assertEquals(emptyList(), dto.toDomain().daily)
    }

    @Test
    fun `WeatherResponseDto with malformed date string throws`() {
        val dto = weatherResponseDto().copy(
            daily = weatherResponseDto().daily.copy(time = listOf("not-a-date", "2026-04-21")),
        )

        assertFailsWith<IllegalArgumentException> { dto.toDomain() }
    }

    @Test
    fun `GeocodingResultDto maps all fields when country and admin1 are present`() {
        val dto = GeocodingResultDto(
            name = "Porto",
            latitude = 41.15,
            longitude = -8.61,
            country = "Portugal",
            admin1 = "Porto District",
        )

        val city = dto.toDomain()

        assertEquals("Porto", city.name)
        assertEquals("Portugal", city.country)
        assertEquals(41.15, city.latitude)
        assertEquals(-8.61, city.longitude)
        assertEquals("Porto District", city.admin1)
    }

    @Test
    fun `GeocodingResultDto falls back to empty country when null`() {
        val dto = GeocodingResultDto(
            name = "Atlantis",
            latitude = 0.0,
            longitude = 0.0,
            country = null,
            admin1 = null,
        )

        val city = dto.toDomain()

        assertEquals("", city.country)
        assertNull(city.admin1)
    }

    private fun weatherResponseDto() = WeatherResponseDto(
        current = CurrentDto(
            temperature = 20.5,
            humidity = 65,
            apparentTemperature = 19.0,
            weatherCode = 1,
            windSpeed = 4.2,
        ),
        daily = DailyDto(
            time = listOf("2026-04-20", "2026-04-21"),
            weatherCode = listOf(1, 61),
            temperatureMax = listOf(22.0, 18.0),
            temperatureMin = listOf(12.0, 10.0),
            apparentTemperatureMax = listOf(21.0, 17.0),
            apparentTemperatureMin = listOf(11.0, 9.0),
            precipitationSum = listOf(0.0, 3.4),
        ),
    )
}
