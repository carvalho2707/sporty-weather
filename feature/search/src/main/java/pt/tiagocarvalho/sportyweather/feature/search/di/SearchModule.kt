package pt.tiagocarvalho.sportyweather.feature.search.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pt.tiagocarvalho.sportyweather.feature.search.SearchViewModel

val searchModule = module {
    viewModel { SearchViewModel(get()) }
}
