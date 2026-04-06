package com.mathewHaug.stClairBrewShop.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "breweries")
data class Brewery(
    @PrimaryKey
    val id: String,
    val name: String,
    val brewery_type: String,
    val city: String,
    val state_province: String,
    val country: String,
    val phone: String?,
    val website_url: String?,
    //returned by the API used for the map pin on the detail screen
    val latitude: String?,
    val longitude: String?
)