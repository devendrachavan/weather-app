package com.snapwork.weatherapp.data.repository

import android.content.Context
import com.snapwork.weatherapp.data.local.WeatherHistoryDao
import com.snapwork.weatherapp.data.remote.WeatherApiService
import com.snapwork.weatherapp.domain.WeatherCondition
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.any
import org.mockito.kotlin.times

/**
 * Unit tests for WeatherRepositoryImpl, ensuring deterministic forecast simulation accuracy
 * and local Room database integration.
 */
class WeatherRepositoryTest {

    private lateinit var context: Context
    private lateinit var apiService: WeatherApiService
    private lateinit var historyDao: WeatherHistoryDao
    private lateinit var repository: WeatherRepository

    @Before
    fun setUp() {
        context = mock(Context::class.java)
        apiService = mock(WeatherApiService::class.java)
        historyDao = mock(WeatherHistoryDao::class.java)
        repository = WeatherRepositoryImpl(context, apiService, historyDao, "TEST_API_KEY")
    }

    @Test
    fun getWeatherForCity_returns_valid_weather_data() = runBlocking {
        val flow = repository.getWeatherForCity("London")
        val result = flow.first()
        
        assertTrue(result.isSuccess)
        val weather = result.getOrNull()
        assertNotNull(weather)
        
        assertEquals("London", weather!!.cityName)
        assertEquals("United Kingdom", weather.country)
        assertEquals("06:12 AM", weather.sunriseTime)
        assertEquals("06:45 PM", weather.sunsetTime)
        assertTrue(weather.currentTemp in 18..32)
        assertTrue(weather.highTemp >= weather.currentTemp)
        assertTrue(weather.lowTemp <= weather.currentTemp)
        assertTrue(weather.humidity in 40..85)
        assertTrue(weather.windSpeed in 5.0..30.0)
        assertTrue(weather.uvIndex in 1..9)
        
        assertEquals(6, weather.hourlyForecast.size)
        assertEquals(5, weather.dailyForecast.size)

        // Verify that the retrieved weather is persisted inside the Room database
        verify(historyDao, times(1)).insertWeatherHistory(any())
    }

    @Test
    fun getWeatherForCity_capitalizes_lowercase_inputs() = runBlocking {
        val flow = repository.getWeatherForCity("tokyo")
        val result = flow.first()
        
        assertTrue(result.isSuccess)
        val weather = result.getOrNull()
        assertNotNull(weather)
        assertEquals("Tokyo", weather!!.cityName)
        verify(historyDao, times(1)).insertWeatherHistory(any())
    }

    @Test
    fun getWeatherForCity_handles_empty_city_name() = runBlocking {
        val flow = repository.getWeatherForCity("")
        val result = flow.first()
        
        assertTrue(result.isSuccess)
        val weather = result.getOrNull()
        assertNotNull(weather)
        assertEquals("San Francisco", weather!!.cityName)
    }

    @Test
    fun getWeatherForCoordinates_returns_valid_weather_data() = runBlocking {
        val flow = repository.getWeatherForCoordinates(37.7749, -122.4194)
        val result = flow.first()
        
        assertTrue(result.isSuccess)
        val weather = result.getOrNull()
        assertNotNull(weather)
        
        assertEquals("Current Location", weather!!.cityName)
        verify(historyDao, times(1)).insertWeatherHistory(any())
    }
}

