package com.example.grocerystorefinder.domain.repository

import com.example.grocerystorefinder.domain.model.Country

/** Remembers the last country, and the last state in each country, between app launches. */
interface SelectedStateRepository {
    // null when no country has been selected yet
    fun getLastCountry(): Country?
    fun saveLastCountry(country: Country)

    // null when no state has been selected in this country yet
    fun getLastState(country: Country): String?
    fun saveLastState(country: Country, stateCode: String)
}
