package pt.tiagocarvalho.sportyweather

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import pt.tiagocarvalho.sportyweather.core.data.di.dataModule
import pt.tiagocarvalho.sportyweather.core.domain.di.domainModule
import pt.tiagocarvalho.sportyweather.core.network.di.networkModule
import pt.tiagocarvalho.sportyweather.feature.search.di.searchModule
import pt.tiagocarvalho.sportyweather.feature.weather.di.weatherModule

class SportyWeatherApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SportyWeatherApplication)
            modules(
                networkModule,
                dataModule,
                domainModule,
                weatherModule,
                searchModule,
            )
        }
    }
}
