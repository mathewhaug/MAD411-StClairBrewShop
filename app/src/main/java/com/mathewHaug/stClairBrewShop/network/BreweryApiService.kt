package com.mathewHaug.stClairBrewShop.network
//Import needed dependancies
import com.mathewHaug.stClairBrewShop.models.Brewery
import retrofit2.http.GET
import retrofit2.http.Query

interface BreweryApiService {
    @GET("breweries")
    suspend fun getBreweries(
        @Query("per_page") perPage: Int = 200 //so we get more than 50 - still not great
    ): List<Brewery>
}