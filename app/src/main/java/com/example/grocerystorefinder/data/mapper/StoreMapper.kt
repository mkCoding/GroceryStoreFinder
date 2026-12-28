package com.example.grocerystorefinder.data.mapper

import com.example.grocerystorefinder.data.local.StoreEntity
import com.example.grocerystorefinder.data.remote.dto.PlacesResponseModel
import com.example.grocerystorefinder.domain.model.Country

/*
Convert API response to Room entities.
 */
fun PlacesResponseModel.toEntities(
    country:Country,
    requestedStateCode:String,
    now:Long = System.currentTimeMillis()
):List<StoreEntity> =

    features.orEmpty().mapNotNull{feature->
        val p = feature.properties?: return@mapNotNull null
        val id = p.placeId ?: return@mapNotNull null
        val name = p.name?.takeIf { it.isNotBlank() }?: return@mapNotNull null
        val lat = p.lat?: return@mapNotNull null
        val lon = p.lon?: return@mapNotNull null
        // Alaska's search area also covers part of Canada, so skip stores from other countries
        if (p.countryCode != null && !p.countryCode.equals(country.code, ignoreCase = true)) {
            return@mapNotNull null
        }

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
            countryCode = country.code,
            stateCode = (p.stateCode?:requestedStateCode).uppercase(),
            latitude = lat,
            longitude = lon,
            phone = p.contact?.phone,
            website = p.website,
            openingHours = p.openingHours,
            lastUpdated =now


        )

    }