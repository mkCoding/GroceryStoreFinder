package com.example.grocerystorefinder.presentation.search

import com.example.grocerystorefinder.domain.model.Store
import org.junit.Assert.assertEquals
import org.junit.Test

class AppendNewTest {

    private fun store(id: String, name: String = id) = Store(
        id = id, name = name, address = null, city = null, state = null, zipCode = null,
        latitude = 0.0, longitude = 0.0, phone = null, website = null, openingHours = null
    )

    @Test
    fun newStoresGoAfterTheOnesAlreadyShown() {
        val result = appendNew(
            shown = listOf(store("b"), store("d")),
            latest = listOf(store("a"), store("b"), store("c"), store("d"))
        )
        assertEquals(listOf("b", "d", "a", "c"), result.map { it.id })
    }

    @Test
    fun shownStoresAreUpdatedAndMissingOnesRemoved() {
        val result = appendNew(
            shown = listOf(store("a"), store("b", "Old")),
            latest = listOf(store("b", "New"))
        )
        assertEquals(listOf(store("b", "New")), result)
    }
}
