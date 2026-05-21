package com.snapwork.weatherapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) providing persistent local SQLite CRUD operations for weather history entries.
 */
@Dao
interface WeatherHistoryDao {

    @Query("SELECT * FROM weather_history ORDER BY timestamp DESC")
    fun getWeatherHistoryFlow(): Flow<List<WeatherHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertWeatherHistory(entity: WeatherHistoryEntity)

    @Delete
    fun deleteWeatherHistoryItem(entity: WeatherHistoryEntity)

    @Query("DELETE FROM weather_history WHERE cityName = :cityName")
    fun deleteHistoryByCityName(cityName: String)
}
