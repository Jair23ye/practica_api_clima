package com.example.apliaciondeclima

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude")  lat: Double,
        @Query("longitude") lon: Double,
        @Query("current")   current: String,
        @Query("timezone")  timezone: String
    ): Response<OpenMeteoResponse>
}

interface GeocodingApi {

    @GET("v1/search")
    suspend fun searchCity(
        @Query("name")     name: String,
        @Query("count")    count: Int = 5,
        @Query("language") language: String = "es"
    ): Response<GeocodingResponse>
}