package com.example.weatherapp.data.remote

import com.example.weatherapp.data.model.CityResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface CityApiService {
    @GET("v1/city")
    suspend fun getCityCoordinates(
        @Header("X-Api-Key") apiKey: String,
        @Query("name") cityName: String,
        @Query("country") country: String? = null
    ): List<CityResponse>
}