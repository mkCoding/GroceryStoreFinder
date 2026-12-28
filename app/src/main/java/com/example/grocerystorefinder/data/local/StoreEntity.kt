package com.example.grocerystorefinder.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/*
  One grocery store row, shaped after a Geoapify Places API
   feature.

 */
@Entity(
    tableName = "stores",
    /*
    index allows searches to get faster which matters when
    the table grows
     */
    indices = [Index(value = ["country_code", "state_code", "name"])]
)

/*
Represents the columns in the DB
 */
data class StoreEntity (
    @PrimaryKey val id: String,
    val name:String,

    @ColumnInfo(name = "formatted_address")
    val formattedAddress:String?,

    val street:String?,
    val city: String?,
    val state:String?,
    @ColumnInfo(name = "country_code") val countryCode:String,
    @ColumnInfo(name = "state_code") val stateCode:String?,
    @ColumnInfo(name = "zip_code") val zipCode:String?,

    val latitude:Double,
    val longitude: Double,
    val phone:String?,
    val website:String?,
    @ColumnInfo(name = "openingHours") val openingHours:String?,
    @ColumnInfo(name = "last_updated") val lastUpdated:Long

)