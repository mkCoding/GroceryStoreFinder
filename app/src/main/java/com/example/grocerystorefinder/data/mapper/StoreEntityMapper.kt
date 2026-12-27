package com.example.grocerystorefinder.data.mapper

import com.example.grocerystorefinder.data.local.StoreEntity
import com.example.grocerystorefinder.domain.model.Store


fun StoreEntity.toDomain(): Store = Store(
    id = id,
    name = name,
    address = street ?: formattedAddress,
    city = city,
    state = state,
    zipCode = zipCode,
    latitude = latitude,
    longitude = longitude,
    phone = phone,
    website = website,
    openingHours = openingHours
)
