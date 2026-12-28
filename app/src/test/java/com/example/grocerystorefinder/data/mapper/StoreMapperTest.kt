package com.example.grocerystorefinder.data.mapper

import com.example.grocerystorefinder.data.remote.dto.FeatureModel
import com.example.grocerystorefinder.data.remote.dto.PlacesResponseModel
import com.example.grocerystorefinder.data.remote.dto.PropertiesModel
import com.example.grocerystorefinder.domain.model.Country
import org.junit.Assert.assertEquals
import org.junit.Test

class StoreMapperTest {

    private fun response(vararg stores: PropertiesModel) =
        PlacesResponseModel(stores.map { FeatureModel(it) })

    private fun store(id: String, country: String?, state: String?) = PropertiesModel(
        placeId = id, name = id, countryCode = country, stateCode = state, lat = 1.0, lon = 2.0
    )

    @Test
    fun storesFromOtherCountriesAreSkipped() {
        val result = response(store("a", "us", "AK"), store("b", "ca", "YT"))
            .toEntities(Country.UNITED_STATES, "AK")
        assertEquals(listOf("a"), result.map { it.id })
    }

    @Test
    fun missingStateCodeUsesTheRequestedOne() {
        val result = response(store("a", "mx", null)).toEntities(Country.MEXICO, "VER").single()
        assertEquals("MX", result.countryCode)
        assertEquals("VER", result.stateCode)
    }
}
