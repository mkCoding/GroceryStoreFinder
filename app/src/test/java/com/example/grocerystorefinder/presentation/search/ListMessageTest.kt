package com.example.grocerystorefinder.presentation.search

import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.model.Store
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ListMessageTest {

    private val store = Store(
        id = "1", name = "Market", address = null, city = null, state = null, zipCode = null,
        latitude = 0.0, longitude = 0.0, phone = null, website = null, openingHours = null
    )

    @Test
    fun asksForAStateFirst() {
        assertEquals(
            "Select a province to see grocery stores",
            listMessage(SearchUIState(country = Country.CANADA, isOffline = true))
        )
    }

    @Test
    fun offlineWithNothingSaved() {
        val state = SearchUIState(stateCode = "GA", isOffline = true, loadFailed = true)
        assertEquals(
            "You're offline. Connect to the internet to load stores for this state",
            listMessage(state)
        )
        assertEquals(
            "You're offline, and no saved stores match your search",
            listMessage(state.copy(query = "kroger"))
        )
    }

    @Test
    fun savedStoresAreShownInsteadOfAMessage() {
        assertNull(
            listMessage(
                SearchUIState(
                    stateCode = "GA", isOffline = true, loadFailed = true, stores = listOf(store)
                )
            )
        )
    }

    @Test
    fun onlineMessages() {
        val state = SearchUIState(stateCode = "GA")
        assertNull(listMessage(state))   // still loading
        assertEquals("No results found", listMessage(state.copy(noResults = true)))
        assertEquals(
            "Couldn't load stores. Check your connection and try again",
            listMessage(state.copy(loadFailed = true))
        )
    }
}
