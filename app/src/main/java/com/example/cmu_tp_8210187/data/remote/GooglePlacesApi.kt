package com.example.cmu_tp_8210187.data.remote

import com.example.cmu_tp_8210187.data.models.restaurant.PlacesResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface GooglePlacesApi {
    @GET("maps/api/place/nearbysearch/json")
    fun getNearbyRestaurants(
        @Query("location") location: String,
        @Query("radius") radius: Int,
        @Query("type") type: String = "restaurant",
        @Query("key") apiKey: String
    ): Call<PlacesResponse>
}
