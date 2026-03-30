package com.mathewHaug.stClairBrewShop.network

import com.mathewHaug.stClairBrewShop.models.Brewery
import retrofit2.http.GET
import retrofit2.http.Query

interface BreweryApiService {

    // by_country is optional pass null for "All" and Retrofit will omit the param.
    // We page through 50 at a time; the ViewModel keeps calling until a page comes
    // back with fewer than perPage results, meaning we've hit the last page.
    @GET("breweries")
    suspend fun getBreweries(
        @Query("by_country") country: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 50
    ): List<Brewery>
}
