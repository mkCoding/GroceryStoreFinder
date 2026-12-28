package com.example.grocerystorefinder.domain.repository

/** Finds the US state the device is in. Needs the location permission. */
fun interface CurrentStateProvider {
    // null when the location is unavailable or outside the US
    suspend fun currentStateCode(): String?
}
