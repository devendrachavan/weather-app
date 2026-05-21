package com.snapwork.weatherapp.domain

/**
 * Weather condition types supported by the application.
 */
enum class WeatherCondition(val description: String) {
    SUNNY("Sunny"),
    RAINY("Rainy"),
    CLOUDY("Cloudy"),
    SNOWY("Snowy")
}

/**
 * Immutable representation of hourly weather forecast details.
 */
data class HourlyForecast(
    val time: String,
    val temperature: Int,
    val condition: WeatherCondition
)

/**
 * Immutable representation of daily weather forecast details.
 */
data class DailyForecast(
    val dayOfWeek: String,
    val temperature: Int,
    val condition: WeatherCondition
)

/**
 * High-fidelity domain model containing detailed weather information.
 */
data class WeatherInfo(
    val cityName: String,
    val country: String,
    val currentTemp: Int,
    val condition: WeatherCondition,
    val highTemp: Int,
    val lowTemp: Int,
    val humidity: Int, // percentage
    val windSpeed: Double, // km/h
    val uvIndex: Int,
    val sunriseTime: String,
    val sunsetTime: String,
    val hourlyForecast: List<HourlyForecast>,
    val dailyForecast: List<DailyForecast>
)
