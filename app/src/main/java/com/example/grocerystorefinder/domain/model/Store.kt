package com.example.grocerystorefinder.domain.model

/** Plain Kotlin model the UI works with. No Room or Retrofit types here. */
data class Store(
    val id: String,
    val name: String,
    val address: String?,
    val city: String?,
    val state: String?,
    val zipCode: String?,
    val latitude: Double,
    val longitude: Double,
    val phone: String?,
    val website: String?,
    val openingHours: String?
)
