package com.example.grocerystorefinder.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PropertiesModel(
    @SerializedName("place_id") val placeId: String? = null,
    val name: String? = null,
    val formatted: String? = null,
    val housenumber: String? = null,
    val street: String? = null,
    val city: String? = null,
    val state: String? = null,
    @SerializedName("state_code") val stateCode: String? = null,
    @SerializedName("country_code") val countryCode: String? = null,
    val postcode: String? = null,
    val lat: Double? = null,
    val lon: Double? = null,
    val website: String? = null,
    @SerializedName("opening_hours") val openingHours: String? = null,
    val contact: ContactModel? = null
)