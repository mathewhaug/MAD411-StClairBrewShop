package com.mathewHaug.stClairBrewShop.models

data class Brewery(
    val id: String,
    val name: String,
    val brewery_type: String,
    val city: String,
    val state_province: String,
    val country: String,
    val phone: String?, //<- Optionals
    val website_url: String? // <- optionals
)