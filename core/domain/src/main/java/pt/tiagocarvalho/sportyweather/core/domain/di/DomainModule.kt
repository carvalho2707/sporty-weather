package pt.tiagocarvalho.sportyweather.core.domain.di

import org.koin.dsl.module
import pt.tiagocarvalho.sportyweather.core.domain.usecase.GetCurrentLocationUseCase
import pt.tiagocarvalho.sportyweather.core.domain.usecase.GetWeatherUseCase
import pt.tiagocarvalho.sportyweather.core.domain.usecase.SearchCitiesUseCase

val domainModule = module {
    factory { GetWeatherUseCase(get()) }
    factory { SearchCitiesUseCase(get()) }
    factory { GetCurrentLocationUseCase(get()) }
}
