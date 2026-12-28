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
        @Query("limit") limit: Int,
        @Query("offset") offset: Int = 0   // how many places to skip, for paging
    ): PlacesResponseModel

    @GET(ApiConstants.GEOCODE_SEARCH_ENDPOINT)
    suspend fun geocodeState(
        @Query("state") state: String,
        @Query("type") type: String = "state",
        @Query("filter") filter: String,   // "countrycode:<code>"
        @Query("limit") limit: Int = 1
    ): PlacesResponseModel

    @GET(ApiConstants.GEOCODE_SEARCH_ENDPOINT)
    suspend fun geocodeCity(
        @Query("text") city: String,
        @Query("type") type: String = "city",
        @Query("filter") filter: String,   // "countrycode:<code>"
        @Query("limit") limit: Int = 1
    ): PlacesResponseModel

    // finds which country and state a location is in
    @GET(ApiConstants.GEOCODE_REVERSE_ENDPOINT)
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("limit") limit: Int = 1
    ): PlacesResponseModel

}