package pt.tiagocarvalho.sportyweather.core.domain.repository

import pt.tiagocarvalho.sportyweather.core.model.Coordinates

interface LocationRepository {
    suspend fun getCurrentLocation(): Result<Coordinates>
}
