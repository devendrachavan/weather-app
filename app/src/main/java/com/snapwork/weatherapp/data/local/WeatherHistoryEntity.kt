package com.snapwork.weatherapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room SQLite table representing the persistent local weather history search records.
 */
@Entity(tableName = "weather_history")
data class WeatherHistoryEntity(
    @PrimaryKey
    val cityName: String,
    val country: String,
    val currentTemp: Int,
    val condition: String, // mapped from WeatherCondition enum name
    val highTemp: Int,
    val lowTemp: Int,
    val humidity: Int,
    val windSpeed: Double,
    val uvIndex: Int,
    val sunriseTime: String,
    val sunsetTime: String,
    val timestamp: Long = System.currentTimeMillis()
)
