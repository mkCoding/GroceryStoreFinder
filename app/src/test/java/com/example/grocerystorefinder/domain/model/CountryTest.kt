package com.example.grocerystorefinder.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CountryTest {

    @Test
    fun everyRegionIsListed() {
        assertEquals(51, Country.UNITED_STATES.regionCodes.size)   // 50 states and DC
        assertEquals(13, Country.CANADA.regionCodes.size)
        assertEquals(32, Country.MEXICO.regionCodes.size)
    }

    @Test
    fun buttonsShowCodesExceptInMexico() {
        assertEquals("GA", Country.UNITED_STATES.regionLabel("GA"))
        assertEquals("ON", Country.CANADA.regionLabel("ON"))
        assertEquals("Jalisco", Country.MEXICO.regionLabel("JAL"))
    }

    @Test
    fun regionIsFoundByNameWhenCodeIsMissing() {
        assertEquals("CMX", Country.MEXICO.findRegionCode("CMX", "Mexico City"))
        assertEquals("VER", Country.MEXICO.findRegionCode(null, "Veracruz"))
        assertEquals("MIC", Country.MEXICO.findRegionCode(null, "Michoacán"))
        assertNull(Country.CANADA.findRegionCode("GA", "Georgia"))
    }

    @Test
    fun countryIsFoundByCode() {
        assertEquals(Country.CANADA, Country.fromCode("ca"))
        assertNull(Country.fromCode("au"))
        assertNull(Country.fromCode(null))
    }
}
