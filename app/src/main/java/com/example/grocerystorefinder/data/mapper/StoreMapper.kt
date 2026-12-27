package com.example.grocerystorefinder.data.mapper

import com.example.grocerystorefinder.data.local.StoreEntity
import com.example.grocerystorefinder.data.remote.dto.PlacesResponseModel

/*
Convert API response to Room entities.
 */
fun PlacesResponseModel.toEntities(
    requestedStateCode:String,
    now:Long = System.currentTimeMillis()
):List<StoreEntity> =

    features.orEmpty().mapNotNull{feature->
        val p = feature.properties?: return@mapNotNull null
        val id = p.placeId ?: return@mapNotNull null
        val name = p.name?.takeIf { it.isNotBlank() }?: return@mapNotNull null
        val lat = p.lat?: return@mapNotNull null
        val lon = p.lon?: return@mapNotNull null

        StoreEntity(
            id = id,
            name = name,
            formattedAddress = p.formatted,
            street = listOfNotNull(p.housenumber, p.street)
                .joinToString(" ")
                .ifBlank { null },
            city = p.city,
            state = p.state,
            zipCode = p.postcode,
            stateCode = (p.stateCode?:requestedStateCode).uppercase(),
            latitude = lat,
            longitude = lon,
            phone = p.contact?.phone,
            website = p.website,
            openingHours = p.openingHours,
            lastUpdated =now


        )

    }