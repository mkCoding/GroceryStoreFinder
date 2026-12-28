package com.example.grocerystorefinder.domain.repository

import kotlinx.coroutines.flow.Flow

enum class NetworkStatus {
    OFFLINE,
    CONNECTED,   // on Wi-Fi or mobile data, but not confirmed to reach the internet yet
    VALIDATED    // Android has confirmed the connection reaches the internet
}

/** Watches the device's connection, over Wi-Fi or mobile data. */
interface NetworkMonitor {
    // emits the current status first, then every change
    val status: Flow<NetworkStatus>
}
