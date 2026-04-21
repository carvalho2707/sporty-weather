package pt.tiagocarvalho.sportyweather.feature.weather.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pt.tiagocarvalho.sportyweather.feature.weather.WeatherViewModel

val weatherModule = module {
    viewModel { WeatherViewModel(get(), get()) }
}
