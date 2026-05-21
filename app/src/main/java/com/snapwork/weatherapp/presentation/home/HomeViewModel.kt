package com.snapwork.weatherapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapwork.weatherapp.data.repository.AuthRepository
import com.snapwork.weatherapp.domain.WeatherInfo
import com.snapwork.weatherapp.domain.usecase.DeleteWeatherHistoryItemUseCase
import com.snapwork.weatherapp.domain.usecase.GetWeatherHistoryUseCase
import com.snapwork.weatherapp.domain.usecase.GetWeatherUseCase
import com.snapwork.weatherapp.utils.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Bottom navigation destinations for the Home screen.
 */
enum class HomeTab {
    CURRENT,
    HISTORY
}

/**
 * UI State for the Home screen, kept fully immutable.
 */
data class HomeUiState(
    val userEmail: String = "",
    val searchQuery: String = "",
    val weatherInfo: WeatherInfo? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentTab: HomeTab = HomeTab.CURRENT,
    val searchHistory: List<WeatherInfo> = emptyList()
)

/**
 * ViewModel managing Home Screen weather dashboard, query inputs, tab selections, and search history.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getWeatherUseCase: GetWeatherUseCase,
    private val getWeatherHistoryUseCase: GetWeatherHistoryUseCase,
    private val deleteWeatherHistoryItemUseCase: DeleteWeatherHistoryItemUseCase,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private fun getDefaultFallbackCity(): String {
        val tzId = java.util.TimeZone.getDefault().id
        return if (tzId.contains("Kolkata", ignoreCase = true) || 
                  tzId.contains("Calcutta", ignoreCase = true) || 
                  tzId.contains("India", ignoreCase = true)) {
            "Mumbai"
        } else {
            "San Francisco"
        }
    }

    init {
        loadUserSession()
        observeWeatherHistory()
        loadWeatherForLocation(getDefaultFallbackCity())
    }

    fun loadWeatherForLocation(fallbackCity: String = getDefaultFallbackCity()) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val location = locationHelper.getCurrentLocation()
                if (location != null) {
                    fetchWeatherByCoordinates(location.latitude, location.longitude)
                } else {
                    fetchWeather(fallbackCity)
                }
            } catch (e: Exception) {
                fetchWeather(fallbackCity)
            }
        }
    }

    private fun fetchWeatherByCoordinates(lat: Double, lon: Double) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            getWeatherUseCase(lat, lon).collect { result ->
                result.fold(
                    onSuccess = { info ->
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                weatherInfo = info,
                                searchQuery = ""
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update { it.copy(isLoading = false, error = error.message ?: "Failed to get weather") }
                    }
                )
            }
        }
    }

    private fun loadUserSession() {
        viewModelScope.launch {
            val email = authRepository.getLoggedInEmail().first() ?: "user@skycast.com"
            _uiState.update { it.copy(userEmail = email) }
        }
    }

    private fun observeWeatherHistory() {
        viewModelScope.launch {
            getWeatherHistoryUseCase().collect { history ->
                _uiState.update { it.copy(searchHistory = history) }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, error = null) }
    }

    fun searchCityWeather() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isNotEmpty()) {
            fetchWeather(query)
        }
    }

    fun fetchWeather(city: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        
        viewModelScope.launch {
            getWeatherUseCase(city).collect { result ->
                result.fold(
                    onSuccess = { info ->
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                weatherInfo = info,
                                searchQuery = ""
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update { it.copy(isLoading = false, error = error.message ?: "Failed to get weather") }
                    }
                )
            }
        }
    }

    fun selectTab(tab: HomeTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun deleteHistoryItem(weather: WeatherInfo) {
        viewModelScope.launch {
            deleteWeatherHistoryItemUseCase(weather)
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onComplete()
        }
    }
}

