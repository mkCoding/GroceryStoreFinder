package com.example.grocerystorefinder.data.remote

/**
 * Turns a state code ("GA") into a Geoapify filter string ("place:<id>").
 * Kept behind an interface so the lookup (geocoding call, cache, or hardcoded map)
 * can change without touching the repository.
 */
fun interface StateFilterProvider {
    suspend fun filterFor(stateCode: String): String
}