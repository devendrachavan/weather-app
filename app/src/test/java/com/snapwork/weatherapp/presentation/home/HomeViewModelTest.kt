package com.snapwork.weatherapp.presentation.home

import com.snapwork.weatherapp.data.repository.AuthRepository
import com.snapwork.weatherapp.domain.WeatherCondition
import com.snapwork.weatherapp.domain.WeatherInfo
import com.snapwork.weatherapp.domain.usecase.DeleteWeatherHistoryItemUseCase
import com.snapwork.weatherapp.domain.usecase.GetWeatherHistoryUseCase
import com.snapwork.weatherapp.domain.usecase.GetWeatherUseCase
import com.snapwork.weatherapp.utils.LocationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever

/**
 * Unit tests verifying HomeViewModel state transitions, city search results, and logout integration
 * using Clean Architecture UseCases.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var getWeatherUseCase: GetWeatherUseCase
    private lateinit var getWeatherHistoryUseCase: GetWeatherHistoryUseCase
    private lateinit var deleteWeatherHistoryItemUseCase: DeleteWeatherHistoryItemUseCase
    private lateinit var locationHelper: LocationHelper
    private lateinit var viewModel: HomeViewModel

    private val mockWeather = WeatherInfo(
        cityName = "San Francisco",
        country = "United States",
        currentTemp = 22,
        condition = WeatherCondition.SUNNY,
        highTemp = 25,
        lowTemp = 16,
        humidity = 60,
        windSpeed = 15.0,
        uvIndex = 5,
        sunriseTime = "06:12 AM",
        sunsetTime = "06:45 PM",
        hourlyForecast = emptyList(),
        dailyForecast = emptyList()
    )

    private val historyFlow = MutableStateFlow<List<WeatherInfo>>(emptyList())
    private lateinit var originalTimeZone: java.util.TimeZone

    @Before
    fun setUp() = runTest {
        originalTimeZone = java.util.TimeZone.getDefault()
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("UTC"))

        Dispatchers.setMain(testDispatcher)
        authRepository = mock(AuthRepository::class.java)
        getWeatherUseCase = mock(GetWeatherUseCase::class.java)
        getWeatherHistoryUseCase = mock(GetWeatherHistoryUseCase::class.java)
        deleteWeatherHistoryItemUseCase = mock(DeleteWeatherHistoryItemUseCase::class.java)
        locationHelper = mock(LocationHelper::class.java)

        // Reset history Flow before each test
        historyFlow.value = listOf(mockWeather)

        // Pre-stub flows demanded by init { } block in HomeViewModel
        whenever(authRepository.getLoggedInEmail()).thenReturn(flowOf("test@skycast.com"))
        whenever(locationHelper.getCurrentLocation()).thenReturn(null)
        whenever(getWeatherUseCase("San Francisco")).thenReturn(flowOf(Result.success(mockWeather)))
        whenever(getWeatherHistoryUseCase()).thenReturn(historyFlow)
        
        viewModel = HomeViewModel(
            authRepository = authRepository,
            getWeatherUseCase = getWeatherUseCase,
            getWeatherHistoryUseCase = getWeatherHistoryUseCase,
            deleteWeatherHistoryItemUseCase = deleteWeatherHistoryItemUseCase,
            locationHelper = locationHelper
        )
    }

    @After
    fun tearDown() {
        java.util.TimeZone.setDefault(originalTimeZone)
        Dispatchers.resetMain()
    }

    @Test
    fun init_loadsUserSessionAndDefaultWeather() = runTest {
        advanceUntilIdle()

        assertEquals("test@skycast.com", viewModel.uiState.value.userEmail)
        assertEquals("San Francisco", viewModel.uiState.value.weatherInfo?.cityName)
        assertFalse(viewModel.uiState.value.isLoading)
        // Verify database flow is observed
        assertEquals(1, viewModel.uiState.value.searchHistory.size)
        assertEquals("San Francisco", viewModel.uiState.value.searchHistory.first().cityName)
    }

    @Test
    fun onSearchQueryChanged_updatesQuery() {
        viewModel.onSearchQueryChanged("New York")
        assertEquals("New York", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun searchCityWeather_doesNotSearchIfQueryIsEmpty() = runTest {
        advanceUntilIdle() // let init finish
        viewModel.onSearchQueryChanged("")
        viewModel.searchCityWeather()
        // verify no additional calls to getWeatherUseCase except the initial default San Francisco load
        verify(getWeatherUseCase).invoke("San Francisco")
    }

    @Test
    fun searchCityWeather_fetchesWeatherIfNotEmpty() = runTest {
        advanceUntilIdle() // let init finish
        val nyWeather = mockWeather.copy(cityName = "New York")
        whenever(getWeatherUseCase("New York")).thenReturn(flowOf(Result.success(nyWeather)))

        viewModel.onSearchQueryChanged("New York")
        viewModel.searchCityWeather()

        advanceUntilIdle()

        assertEquals("New York", viewModel.uiState.value.weatherInfo?.cityName)
        assertEquals("", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun fetchWeather_fails_updatesError() = runTest {
        advanceUntilIdle() // let init finish
        whenever(getWeatherUseCase("London"))
            .thenReturn(flowOf(Result.failure(Exception("City not found"))))

        viewModel.fetchWeather("London")

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.error != null)
        assertEquals("City not found", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun logout_callsRepositoryAndCallback() = runTest {
        advanceUntilIdle() // let init finish
        var callbackCalled = false
        viewModel.logout { callbackCalled = true }

        advanceUntilIdle()

        verify(authRepository).logout()
        assertTrue(callbackCalled)
    }

    @Test
    fun selectTab_updatesCurrentTab() {
        assertEquals(HomeTab.CURRENT, viewModel.uiState.value.currentTab)
        viewModel.selectTab(HomeTab.HISTORY)
        assertEquals(HomeTab.HISTORY, viewModel.uiState.value.currentTab)
    }

    @Test
    fun viewModel_observes_live_history_emissions() = runTest {
        advanceUntilIdle() // let init finish
        assertEquals(1, viewModel.uiState.value.searchHistory.size)

        // Simulate database updates from Room
        val nyWeather = mockWeather.copy(cityName = "New York")
        historyFlow.value = listOf(nyWeather, mockWeather)
        advanceUntilIdle()

        val history = viewModel.uiState.value.searchHistory
        assertEquals(2, history.size)
        assertEquals("New York", history[0].cityName)
        assertEquals("San Francisco", history[1].cityName)
    }

    @Test
    fun deleteHistoryItem_triggersUseCase() = runTest {
        advanceUntilIdle() // let init finish
        
        viewModel.deleteHistoryItem(mockWeather)
        advanceUntilIdle()
        
        verify(deleteWeatherHistoryItemUseCase).invoke(mockWeather)
    }
}

