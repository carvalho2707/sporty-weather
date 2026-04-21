package pt.tiagocarvalho.sportyweather.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import pt.tiagocarvalho.sportyweather.core.model.City

@Composable
fun SearchRoute(
    onNavigateBack: () -> Unit,
    onCitySelected: (City) -> Unit,
) {
    val viewModel: SearchViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SearchEffect.NavigateBackWithCity -> onCitySelected(effect.city)
            }
        }
    }

    SearchScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onCitySelected = viewModel::onCitySelected,
        onNavigateBack = onNavigateBack,
    )
}
