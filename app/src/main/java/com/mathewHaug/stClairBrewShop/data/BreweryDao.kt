package com.mathewHaug.stClairBrewShop.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mathewHaug.stClairBrewShop.models.Brewery
import kotlinx.coroutines.flow.Flow

@Dao
interface BreweryDao {

    @Query("SELECT * FROM breweries")
    fun getAllBreweries(): Flow<List<Brewery>>

    @Query("SELECT * FROM breweries WHERE country = :country")
    fun getBreweriesByCountry(country: String): Flow<List<Brewery>>

    @Query("SELECT * FROM breweries WHERE brewery_type = :type")
    fun getBreweriesByType(type: String): Flow<List<Brewery>>

    @Query("SELECT * FROM breweries WHERE city LIKE '%' || :search || '%'")
    fun searchByCity(search: String): Flow<List<Brewery>>


    /*
     If a brewery with the same primary key already exists
     it replaces it instead of crashing
     this is perfect for our use case where the API returns the same breweries
     on every call
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(breweries: List<Brewery>)

    @Query("DELETE FROM breweries")
    suspend fun deleteAll()

    // Used by the detail screen to load a single brewery by its ID.
    @Query("SELECT * FROM breweries WHERE id = :id")
    suspend fun getBreweryById(id: String): Brewery?

}