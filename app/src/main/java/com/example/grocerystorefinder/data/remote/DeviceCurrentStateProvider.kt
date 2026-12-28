package com.example.grocerystorefinder.data.remote

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.model.SelectedRegion
import com.example.grocerystorefinder.domain.repository.CurrentStateProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

/** Uses the device's approximate location, then asks Geoapify which state it is in. */
class DeviceCurrentStateProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: GeoapifyApi
) : CurrentStateProvider {

    override suspend fun currentRegion(): SelectedRegion? =
        try {
            findLocation()?.let { location ->
                val place = api.reverseGeocode(location.latitude, location.longitude)
                    .features?.firstOrNull()?.properties
                val country = Country.fromCode(place?.countryCode)
                country?.findRegionCode(place?.stateCode, place?.state)
                    ?.let { SelectedRegion(country, it) }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // offline, permission removed, or location unavailable. The message is left out because
            // it can contain the request URL, which has the API key and location in it
            Log.w("CurrentState", "Could not find the current state: ${e.javaClass.simpleName}")
            null
        }

    @SuppressLint("MissingPermission")   // requested by MainActivity; a SecurityException is caught above
    private suspend fun findLocation(): Location? {
        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val available = manager.allProviders
        val providers = buildList {
            // before Android 12, approximate location only works with the network provider
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.GPS_PROVIDER)
        }.filter { it in available && manager.isProviderEnabled(it) }

        // a recent location is enough to know the state, and is instant
        providers.mapNotNull { manager.getLastKnownLocation(it) }
            .maxByOrNull { it.elapsedRealtimeNanos }
            ?.takeIf {
                SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos <
                    MAX_LOCATION_AGE.inWholeNanoseconds
            }
            ?.let { return it }

        for (provider in providers) {
            withTimeoutOrNull(PROVIDER_TIMEOUT) { requestLocation(manager, provider) }
                ?.let { return it }
        }
        return null
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestLocation(manager: LocationManager, provider: String): Location? =
        suspendCancellableCoroutine { continuation ->
            val signal = CancellationSignal()
            continuation.invokeOnCancellation { signal.cancel() }
            LocationManagerCompat.getCurrentLocation(
                manager, provider, signal, ContextCompat.getMainExecutor(context)
            ) { location: Location? ->
                if (continuation.isActive) continuation.resume(location)
            }
        }

    private companion object {
        val MAX_LOCATION_AGE = 1.hours
        val PROVIDER_TIMEOUT = 10.seconds
    }
}
