package com.mathewHaug.stClairBrewShop.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/*
 Separate table just for favourite brewery IDs.
 Keeping this separate from the breweries table means the isFavourite
 state survives API refreshes every time we re-fetch breweries we do
 insertAll with REPLACE, which would wipe an isFavourite column.
 This table is only touched when the user taps the heart icon.
 */
@Entity(tableName = "favourites")
data class Favourite(
    @PrimaryKey
    val breweryId: String
)
