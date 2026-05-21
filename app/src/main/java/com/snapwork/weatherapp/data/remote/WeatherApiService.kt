package com.snapwork.weatherapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit api definition query endpoints for OpenWeather services.
 */
interface WeatherApiService {

    @GET("weather")
    suspend fun getWeatherForCity(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): WeatherDto

    @GET("weather")
    suspend fun getWeatherForCoordinates(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): WeatherDto
}
