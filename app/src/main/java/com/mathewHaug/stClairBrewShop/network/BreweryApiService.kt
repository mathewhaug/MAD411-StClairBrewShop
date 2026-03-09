package com.mathewHaug.stClairBrewShop.network
//Import needed dependancies
import com.mathewHaug.stClairBrewShop.models.Brewery
import retrofit2.http.GET
import retrofit2.http.Query

interface BreweryApiService {
    @GET("breweries")
    suspend fun getBreweries(
        @Query("by_country") country: String = "canada"
    ): List<Brewery>
}