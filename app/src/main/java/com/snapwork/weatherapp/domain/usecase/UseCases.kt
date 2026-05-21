package com.snapwork.weatherapp.domain.usecase

import com.snapwork.weatherapp.data.repository.WeatherRepository
import com.snapwork.weatherapp.domain.WeatherInfo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * UseCase to search and retrieve live weather metrics for a city.
 */
class GetWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    operator fun invoke(city: String): Flow<Result<WeatherInfo>> {
        return repository.getWeatherForCity(city)
    }

    operator fun invoke(lat: Double, lon: Double): Flow<Result<WeatherInfo>> {
        return repository.getWeatherForCoordinates(lat, lon)
    }
}

/**
 * UseCase to observe local SQLite weather search history emissions in real-time.
 */
class GetWeatherHistoryUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    operator fun invoke(): Flow<List<WeatherInfo>> {
        return repository.getWeatherHistory()
    }
}

/**
 * UseCase to delete a persistent weather record log from the SQLite database.
 */
class DeleteWeatherHistoryItemUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(weather: WeatherInfo) {
        repository.deleteWeatherHistoryItem(weather)
    }
}
