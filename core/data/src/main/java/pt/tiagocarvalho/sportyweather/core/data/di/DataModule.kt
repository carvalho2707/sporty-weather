package pt.tiagocarvalho.sportyweather.core.data.di

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import pt.tiagocarvalho.sportyweather.core.data.repository.GeocodingRepositoryImpl
import pt.tiagocarvalho.sportyweather.core.data.repository.LocationRepositoryImpl
import pt.tiagocarvalho.sportyweather.core.data.repository.WeatherRepositoryImpl
import pt.tiagocarvalho.sportyweather.core.domain.repository.GeocodingRepository
import pt.tiagocarvalho.sportyweather.core.domain.repository.LocationRepository
import pt.tiagocarvalho.sportyweather.core.domain.repository.WeatherRepository

val dataModule = module {
    single<WeatherRepository> { WeatherRepositoryImpl(get()) }
    single<GeocodingRepository> { GeocodingRepositoryImpl(get()) }
    single<LocationRepository> { LocationRepositoryImpl(androidContext()) }
}
