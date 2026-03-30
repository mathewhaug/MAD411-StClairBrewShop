package com.mathewHaug.stClairBrewShop.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mathewHaug.stClairBrewShop.models.Brewery
import com.mathewHaug.stClairBrewShop.models.Favourite
import kotlinx.coroutines.flow.Flow

@Dao
interface FavouriteDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavourite(favourite: Favourite)

    @Delete
    suspend fun removeFavourite(favourite: Favourite)

    // Returns all brewery IDs that have been favourited used to build the
    // favouriteIds set in the ViewModel so every card knows its heart state
    @Query("SELECT breweryId FROM favourites")
    fun getAllFavouriteIds(): Flow<List<String>>

    // Full brewery details for every favourited brewery, used by FavouritesScreen
    @Query("SELECT * FROM breweries WHERE id IN (SELECT breweryId FROM favourites)")
    fun getFavouriteBreweries(): Flow<List<Brewery>>
}
