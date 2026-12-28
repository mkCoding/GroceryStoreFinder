package com.example.grocerystorefinder.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.example.grocerystorefinder.domain.repository.NetworkMonitor
import com.example.grocerystorefinder.domain.repository.NetworkStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class DeviceNetworkMonitor @Inject constructor(
    @param:ApplicationContext private val context: Context
) : NetworkMonitor {

    override val status: Flow<NetworkStatus> = callbackFlow {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                trySend(networkCapabilities.toStatus())
            }

            override fun onLost(network: Network) {
                trySend(NetworkStatus.OFFLINE)
            }
        }

        // the callback isn't called at all when the device starts out offline
        trySend(manager.getNetworkCapabilities(manager.activeNetwork).toStatus())
        manager.registerDefaultNetworkCallback(callback)
        awaitClose { manager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged().conflate()

    private fun NetworkCapabilities?.toStatus(): NetworkStatus = when {
        this == null || !hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ->
            NetworkStatus.OFFLINE
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) -> NetworkStatus.VALIDATED
        else -> NetworkStatus.CONNECTED
    }
}
