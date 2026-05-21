package com.snapwork.weatherapp.di

import android.content.Context
import androidx.room.Room
import com.snapwork.weatherapp.BuildConfig
import com.snapwork.weatherapp.data.local.SessionManager
import com.snapwork.weatherapp.data.local.WeatherDatabase
import com.snapwork.weatherapp.data.local.WeatherHistoryDao
import com.snapwork.weatherapp.data.remote.WeatherApiService
import com.snapwork.weatherapp.data.repository.AuthRepository
import com.snapwork.weatherapp.data.repository.AuthRepositoryImpl
import com.snapwork.weatherapp.data.repository.WeatherRepository
import com.snapwork.weatherapp.data.repository.WeatherRepositoryImpl
import com.snapwork.weatherapp.utils.LocationHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSessionManager(
        @ApplicationContext context: Context
    ): SessionManager {
        return SessionManager(context)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        sessionManager: SessionManager
    ): AuthRepository {
        return AuthRepositoryImpl(sessionManager)
    }

    @Provides
    @Singleton
    fun provideLocationHelper(
        @ApplicationContext context: Context
    ): LocationHelper {
        return LocationHelper(context)
    }

    @Provides
    @Singleton
    fun provideWeatherDatabase(
        @ApplicationContext context: Context
    ): WeatherDatabase {
        return Room.databaseBuilder(
            context,
            WeatherDatabase::class.java,
            "weather_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideWeatherHistoryDao(database: WeatherDatabase): WeatherHistoryDao {
        return database.weatherHistoryDao()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideWeatherApiService(okHttpClient: OkHttpClient): WeatherApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideWeatherRepository(
        @ApplicationContext context: Context,
        apiService: WeatherApiService,
        historyDao: WeatherHistoryDao
    ): WeatherRepository {
        val apiKey = BuildConfig.OPENWEATHER_API_KEY
        return WeatherRepositoryImpl(
            context = context,
            apiService = apiService,
            historyDao = historyDao,
            apiKey = apiKey
        )
    }
}
