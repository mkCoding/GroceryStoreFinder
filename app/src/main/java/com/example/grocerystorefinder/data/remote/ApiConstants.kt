package com.example.grocerystorefinder.data.remote

object ApiConstants{
    //GeoApify
    // https://api.geoapify.com/v2/places?categories=commercial.supermarket&filter=place:51c73b964ee00c55c059b033fd45d0ec4040f00101f9015972800000000000c002069203065475636b6572&lang=en&limit=20&apiKey=YOUR_API_KEY

    // https://api.geoapify.com/v2/places?categories=commercial.supermarket&name=Kroger&filter=place:STATE_PLACE_ID&limit=50&apiKey=YOUR_KEY

    const val BASE_URL = "https://api.geoapify.com/"
    const val PLACES_ENDPOINT = "v2/places"
    const val GEOCODE_SEARCH_ENDPOINT = "v1/geocode/search"
    const val GEOCODE_REVERSE_ENDPOINT = "v1/geocode/reverse"
}