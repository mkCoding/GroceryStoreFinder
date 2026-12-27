package com.example.grocerystorefinder.data.remote

import com.example.grocerystorefinder.data.remote.dto.PlacesResponseModel
import retrofit2.http.GET
import retrofit2.http.Query

/*
This interface describes how to talk
to Geoapify

- its a Retrofit Interface, meaning its a list
of HTTP calls your app can make to Geoapify written as kotlin functions
 */
interface GeoapifyApi {

    @GET(ApiConstants.PLACES_ENDPOINT)
    suspend fun searchPlaces(
        // Query params in endpoint
        @Query("categories") categories: String = "commercial.supermarket",
        @Query("name") name: String? = null,
        @Query("filter") filter: String,   // "place:<id>"
        @Query("limit") limit: Int = 50
    ): PlacesResponseModel

    @GET(ApiConstants.GEOCODE_SEARCH_ENDPOINT)
    suspend fun geocodeState(
        @Query("state") state: String,
        @Query("type") type: String = "state",
        @Query("filter") filter: String = "countrycode:us",
        @Query("limit") limit: Int = 1
    ): PlacesResponseModel

}