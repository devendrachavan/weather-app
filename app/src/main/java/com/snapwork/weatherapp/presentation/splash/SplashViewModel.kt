package com.snapwork.weatherapp.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapwork.weatherapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Splash Screen, checking if an active user session exists during startup.
 */
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _navigationState = MutableStateFlow<SplashNavigationState>(SplashNavigationState.Idle)
    val navigationState: StateFlow<SplashNavigationState> = _navigationState

    fun checkSession() {
        viewModelScope.launch {
            // Retrieve session status from preferences
            val isLoggedIn = authRepository.isLoggedIn().first()
            if (isLoggedIn) {
                _navigationState.value = SplashNavigationState.NavigateToHome
            } else {
                _navigationState.value = SplashNavigationState.NavigateToLogin
            }
        }
    }
}

sealed interface SplashNavigationState {
    object Idle : SplashNavigationState
    object NavigateToHome : SplashNavigationState
    object NavigateToLogin : SplashNavigationState
}
