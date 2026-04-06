package io.snapstop.weatherdbu.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

data class LatLon(val lat: Double, val lon: Double, val cityName: String = "")

@Singleton
class LocationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Result<LatLon> =
        suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        val city = reverseGeocode(loc.latitude, loc.longitude)
                        cont.resume(Result.success(LatLon(loc.latitude, loc.longitude, city)))
                    } else cont.resume(Result.failure(Exception("Location null")))
                }
                .addOnFailureListener { cont.resume(Result.failure(it)) }
            cont.invokeOnCancellation { cts.cancel() }
        }

    fun geocodeCity(city: String): Result<LatLon> = runCatching {
        val geocoder = Geocoder(context, Locale.getDefault())
        @Suppress("DEPRECATION")
        val addresses = geocoder.getFromLocationName(city, 1)
        if (addresses.isNullOrEmpty()) throw Exception("City not found")
        val addr = addresses.first()
        LatLon(addr.latitude, addr.longitude, addr.locality ?: city)
    }

    private fun reverseGeocode(lat: Double, lon: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
            addr?.locality ?: addr?.adminArea ?: "Unknown"
        } catch (e: Exception) { "Unknown" }
    }
}