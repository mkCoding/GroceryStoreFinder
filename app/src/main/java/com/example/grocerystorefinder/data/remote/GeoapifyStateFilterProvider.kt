package com.example.grocerystorefinder.data.remote

import com.example.grocerystorefinder.domain.model.UsStates
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeoapifyStateFilterProvider @Inject constructor(
    private val api: GeoapifyApi
) : StateFilterProvider {

    private val cache = mutableMapOf<String, String>()
    private val mutex = Mutex()

    override suspend fun filterFor(stateCode: String): String {
        val code = stateCode.trim().uppercase()
        require(code.isNotEmpty()) { "State code must not be blank" }

        // Geoapify's place filter returns nothing for Alaska, so search a rectangle instead
        if (code == "AK") return ALASKA_FILTER

        return mutex.withLock {
            cache[code]?.let { return@withLock it }

            val stateQuery = UsStates.namesByCode[code] ?: code
            val response = api.geocodeState(state = stateQuery)
            val placeId = response.features
                ?.firstOrNull()
                ?.properties
                ?.placeId
                ?.takeIf { it.isNotBlank() }
                ?: error("No Geoapify place_id found for state: $code")

            "place:$placeId".also { cache[code] = it }
        }
    }

    private companion object {
        // west,south,east,north. Stops at the 180 degree line, so the far western Aleutians are left out
        const val ALASKA_FILTER = "rect:-179.9,51,-129.9,71.5"
    }
}
