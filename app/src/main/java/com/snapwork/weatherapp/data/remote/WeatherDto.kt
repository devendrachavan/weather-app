package com.snapwork.weatherapp.data.remote

import com.google.gson.annotations.SerializedName

/**
 * High-fidelity Data Transfer Object (DTO) modeling OpenWeather API current weather results.
 */
data class WeatherDto(
    @SerializedName("name") val name: String,
    @SerializedName("sys") val sys: SysDto,
    @SerializedName("main") val main: MainDto,
    @SerializedName("wind") val wind: WindDto,
    @SerializedName("weather") val weather: List<WeatherDescriptionDto>
)

data class SysDto(
    @SerializedName("country") val country: String,
    @SerializedName("sunrise") val sunrise: Long, // Epoch timestamp (seconds)
    @SerializedName("sunset") val sunset: Long   // Epoch timestamp (seconds)
)

data class MainDto(
    @SerializedName("temp") val temp: Double,
    @SerializedName("temp_min") val tempMin: Double,
    @SerializedName("temp_max") val tempMax: Double,
    @SerializedName("humidity") val humidity: Int
)

data class WindDto(
    @SerializedName("speed") val speed: Double
)

data class WeatherDescriptionDto(
    @SerializedName("main") val main: String, // e.g. "Clear", "Clouds", "Rain"
    @SerializedName("description") val description: String,
    @SerializedName("icon") val icon: String // e.g. "01d"
)
