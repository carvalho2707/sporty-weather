package pt.tiagocarvalho.sportyweather.core.data.repository

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import pt.tiagocarvalho.sportyweather.core.domain.repository.LocationRepository
import pt.tiagocarvalho.sportyweather.core.model.Coordinates
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class LocationRepositoryImpl(
    private val context: Context,
) : LocationRepository {

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): Result<Coordinates> = runCatching {
        withTimeout(LOCATION_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                val client = LocationServices.getFusedLocationProviderClient(context)
                val cancellationTokenSource = CancellationTokenSource()

                continuation.invokeOnCancellation {
                    cancellationTokenSource.cancel()
                }

                client.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.token,
                ).addOnSuccessListener { location ->
                    if (location != null) {
                        continuation.resume(
                            Coordinates(location.latitude, location.longitude),
                        )
                    } else {
                        continuation.resumeWithException(
                            IllegalStateException("Location is null"),
                        )
                    }
                }.addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }
            }
        }
    }

    private companion object {
        const val LOCATION_TIMEOUT_MS = 10_000L
    }
}
