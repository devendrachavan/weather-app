package com.snapwork.weatherapp.presentation.splash

import com.snapwork.weatherapp.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever

/**
 * Unit tests verifying SplashViewModel's ability to correctly route users based on session presence.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: SplashViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepository = mock(AuthRepository::class.java)
        viewModel = SplashViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun checkSession_navigatesToHome_whenUserIsLoggedIn() = runTest {
        whenever(authRepository.isLoggedIn()).thenReturn(flowOf(true))

        viewModel.checkSession()

        advanceUntilIdle()

        assertEquals(SplashNavigationState.NavigateToHome, viewModel.navigationState.value)
    }

    @Test
    fun checkSession_navigatesToLogin_whenUserIsNotLoggedIn() = runTest {
        whenever(authRepository.isLoggedIn()).thenReturn(flowOf(false))

        viewModel.checkSession()

        advanceUntilIdle()

        assertEquals(SplashNavigationState.NavigateToLogin, viewModel.navigationState.value)
    }
}
