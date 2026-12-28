package com.example.grocerystorefinder.presentation.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WebsiteUrlTest {

    @Test
    fun webAddressesAreKept() {
        assertEquals("https://www.kroger.com/stores", websiteUrl("https://www.kroger.com/stores"))
        assertEquals("http://kroger.com", websiteUrl(" http://kroger.com "))
    }

    @Test
    fun missingHttpsIsAdded() {
        assertEquals("https://www.kroger.com", websiteUrl("www.kroger.com"))
    }

    @Test
    fun spacesAreEncoded() {
        assertEquals("https://facebook.com/the%20local", websiteUrl("https://facebook.com/the local"))
    }

    @Test
    fun otherTextIsNotALink() {
        assertNull(websiteUrl("mailto:store@example.com"))
        assertNull(websiteUrl("none"))
    }
}
