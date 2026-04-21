package pt.tiagocarvalho.sportyweather.feature.weather

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import org.koin.compose.viewmodel.koinViewModel
import pt.tiagocarvalho.sportyweather.core.model.City

private val LocationPermissions = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

@Composable
fun WeatherRoute(
    onNavigateToSearch: () -> Unit,
    initialCity: City? = null,
) {
    val viewModel: WeatherViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val granted = permissions.values.any { it }
        val activity = context as? Activity
        val shouldShowRationale = activity?.let {
            LocationPermissions.any { perm ->
                ActivityCompat.shouldShowRequestPermissionRationale(it, perm)
            }
        } == true
        viewModel.onLocationPermissionResult(
            granted = granted,
            shouldShowRationale = shouldShowRationale,
        )
    }

    LaunchedEffect(initialCity) {
        if (initialCity != null) {
            viewModel.loadWeatherForCity(initialCity)
            return@LaunchedEffect
        }
        val hasPermission = LocationPermissions.any { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
        viewModel.onStart(hasPermission)
        if (!hasPermission) {
            permissionLauncher.launch(LocationPermissions)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                WeatherEffect.NavigateToSearch -> onNavigateToSearch()
            }
        }
    }

    WeatherScreen(
        uiState = uiState,
        onSearchClick = viewModel::onSearchClick,
        onRefresh = viewModel::refresh,
        onRequestLocationPermission = { permissionLauncher.launch(LocationPermissions) },
        onOpenAppSettings = { context.openAppSettings() },
    )
}

private fun Context.openAppSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}
