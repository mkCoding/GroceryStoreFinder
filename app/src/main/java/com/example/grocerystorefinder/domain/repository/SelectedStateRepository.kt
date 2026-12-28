package com.example.grocerystorefinder.domain.repository

/** Remembers the last state the user looked at, between app launches. */
interface SelectedStateRepository {
    // null when no state has been selected yet
    fun getLastState(): String?
    fun saveLastState(stateCode: String)
}
