package pt.tiagocarvalho.sportyweather.core.designsystem.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.FilterDrama
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import pt.tiagocarvalho.sportyweather.core.designsystem.R

@Composable
fun WeatherIcon(
    weatherCode: Int,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    val (icon, descriptionRes) = when (weatherCode) {
        0 -> Icons.Filled.WbSunny to R.string.weather_desc_clear
        1, 2 -> Icons.Filled.FilterDrama to R.string.weather_desc_partly_cloudy
        3 -> Icons.Filled.Cloud to R.string.weather_desc_overcast
        45, 48 -> Icons.Filled.WbCloudy to R.string.weather_desc_fog
        in 51..57 -> Icons.Filled.Grain to R.string.weather_desc_drizzle
        in 61..67 -> Icons.Filled.WaterDrop to R.string.weather_desc_rain
        in 71..77 -> Icons.Filled.AcUnit to R.string.weather_desc_snow
        in 80..82 -> Icons.Filled.WaterDrop to R.string.weather_desc_showers
        in 85..86 -> Icons.Filled.AcUnit to R.string.weather_desc_snow_showers
        in 95..99 -> Icons.Filled.Thunderstorm to R.string.weather_desc_thunderstorm
        else -> Icons.Filled.Cloud to R.string.weather_desc_unknown
    }

    Icon(
        imageVector = icon,
        contentDescription = stringResource(descriptionRes),
        modifier = modifier,
        tint = tint,
    )
}
