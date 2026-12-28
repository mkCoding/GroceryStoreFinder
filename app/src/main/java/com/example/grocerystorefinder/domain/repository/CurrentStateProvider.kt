package com.example.grocerystorefinder.domain.repository

import com.example.grocerystorefinder.domain.model.SelectedRegion

/** Finds the country and state the device is in. Needs the location permission. */
fun interface CurrentStateProvider {
    // null when the location is unavailable or outside the supported countries
    suspend fun currentRegion(): SelectedRegion?
}
