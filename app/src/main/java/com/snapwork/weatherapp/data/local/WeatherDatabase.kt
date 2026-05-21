package com.snapwork.weatherapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Main Room SQLite database maintaining the local persistent cached schemas.
 */
@Database(
    entities = [WeatherHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weatherHistoryDao(): WeatherHistoryDao
}
