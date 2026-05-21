package com.snapwork.weatherapp.presentation.auth.login

import com.snapwork.weatherapp.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever

/**
 * Unit tests verifying LoginViewModel input validation states, loading states, and callback handling.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepository = mock(AuthRepository::class.java)
        viewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onEmailChanged_updatesState() {
        viewModel.onEmailChanged("newemail@skycast.com")
        assertEquals("newemail@skycast.com", viewModel.uiState.value.email)
        assertNull(viewModel.uiState.value.emailError)
    }

    @Test
    fun onPasswordChanged_updatesState() {
        viewModel.onPasswordChanged("pass123")
        assertEquals("pass123", viewModel.uiState.value.password)
        assertNull(viewModel.uiState.value.passwordError)
    }

    @Test
    fun onPasswordVisibilityToggled_togglesVisibility() {
        assertFalse(viewModel.uiState.value.passwordVisible)
        viewModel.onPasswordVisibilityToggled()
        assertTrue(viewModel.uiState.value.passwordVisible)
    }

    @Test
    fun login_withEmptyEmailAndPassword_showsValidationErrors() = runTest {
        var successCalled = false
        viewModel.login { successCalled = true }
        
        assertEquals("Email cannot be empty", viewModel.uiState.value.emailError)
        assertEquals("Password cannot be empty", viewModel.uiState.value.passwordError)
        assertFalse(successCalled)
    }

    @Test
    fun login_withInvalidEmailAndShortPassword_showsValidationErrors() = runTest {
        viewModel.onEmailChanged("invalid")
        viewModel.onPasswordChanged("123")
        
        viewModel.login {}
        
        assertEquals("Please enter a valid email address", viewModel.uiState.value.emailError)
        assertEquals("Password must be at least 6 characters", viewModel.uiState.value.passwordError)
    }

    @Test
    fun login_succeeds_triggersOnSuccess() = runTest {
        viewModel.onEmailChanged("test@skycast.com")
        viewModel.onPasswordChanged("password123")
        
        whenever(authRepository.login("test@skycast.com", "password123"))
            .thenReturn(Result.success(Unit))
            
        var successCalled = false
        viewModel.login { successCalled = true }
        
        advanceUntilIdle()
        
        assertTrue(successCalled)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.loginError)
    }

    @Test
    fun login_fails_showsErrorMessage() = runTest {
        viewModel.onEmailChanged("test@skycast.com")
        viewModel.onPasswordChanged("wrongpassword")
        
        whenever(authRepository.login("test@skycast.com", "wrongpassword"))
            .thenReturn(Result.failure(Exception("Invalid email or password")))
            
        var successCalled = false
        viewModel.login { successCalled = true }
        
        advanceUntilIdle()
        
        assertFalse(successCalled)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Invalid email or password", viewModel.uiState.value.loginError)
    }
}
