package com.example.grocerystorefinder.data.remote

import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.model.MexicanStates
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeoapifyStateFilterProvider @Inject constructor(
    private val api: GeoapifyApi
) : StateFilterProvider {

    // keyed by country and code, because countries can share codes
    private val cache = mutableMapOf<Pair<Country, String>, String>()
    private val mutex = Mutex()

    override suspend fun filterFor(country: Country, stateCode: String): String {
        val code = stateCode.trim().uppercase()
        require(code.isNotEmpty()) { "State code must not be blank" }

        // Geoapify's place filter returns nothing for Alaska, so search a rectangle instead
        if (country == Country.UNITED_STATES && code == "AK") return ALASKA_FILTER

        return mutex.withLock {
            val key = country to code
            cache[key]?.let { return@withLock it }

            val name = country.regionNamesByCode[code] ?: code
            val countryFilter = "countrycode:${country.code.lowercase()}"
            // Geoapify treats Mexico City as a city, not a state
            val response = if (country == Country.MEXICO && code == MexicanStates.MEXICO_CITY) {
                api.geocodeCity(city = name, filter = countryFilter)
            } else {
                api.geocodeState(state = name, filter = countryFilter)
            }
            val placeId = response.features
                ?.firstOrNull()
                ?.properties
                ?.placeId
                ?.takeIf { it.isNotBlank() }
                ?: error("No Geoapify place_id found for ${country.code} state: $code")

            "place:$placeId".also { cache[key] = it }
        }
    }

    private companion object {
        // west,south,east,north. Stops at the 180 degree line, so the far western Aleutians are left out
        const val ALASKA_FILTER = "rect:-179.9,51,-129.9,71.5"
    }
}
