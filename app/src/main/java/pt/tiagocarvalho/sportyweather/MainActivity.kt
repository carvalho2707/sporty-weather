package pt.tiagocarvalho.sportyweather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pt.tiagocarvalho.sportyweather.core.designsystem.theme.SportyWeatherTheme
import pt.tiagocarvalho.sportyweather.navigation.SportyWeatherNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SportyWeatherTheme {
                SportyWeatherNavHost()
            }
        }
    }
}
