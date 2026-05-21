package com.snapwork.weatherapp.presentation.auth.register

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
 * Unit tests verifying RegisterViewModel input validation state changes, mismatch tracking, and registration loops.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepository = mock(AuthRepository::class.java)
        viewModel = RegisterViewModel(authRepository)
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
    fun onConfirmPasswordChanged_updatesState() {
        viewModel.onConfirmPasswordChanged("pass123")
        assertEquals("pass123", viewModel.uiState.value.confirmPassword)
        assertNull(viewModel.uiState.value.confirmPasswordError)
    }

    @Test
    fun register_withEmptyFields_showsValidationErrors() = runTest {
        viewModel.register {}
        assertEquals("Email cannot be empty", viewModel.uiState.value.emailError)
        assertEquals("Password cannot be empty", viewModel.uiState.value.passwordError)
        assertEquals("Please confirm your password", viewModel.uiState.value.confirmPasswordError)
    }

    @Test
    fun register_withNonMatchingPasswords_showsMismatchError() = runTest {
        viewModel.onEmailChanged("test@skycast.com")
        viewModel.onPasswordChanged("password123")
        viewModel.onConfirmPasswordChanged("password456")
        
        viewModel.register {}
        
        assertEquals("Passwords do not match", viewModel.uiState.value.confirmPasswordError)
    }

    @Test
    fun register_succeeds_triggersOnSuccess() = runTest {
        viewModel.onEmailChanged("test@skycast.com")
        viewModel.onPasswordChanged("password123")
        viewModel.onConfirmPasswordChanged("password123")
        
        whenever(authRepository.register("test@skycast.com", "password123"))
            .thenReturn(Result.success(Unit))
            
        var successCalled = false
        viewModel.register { successCalled = true }
        
        advanceUntilIdle()
        
        assertTrue(successCalled)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.registerError)
    }

    @Test
    fun register_fails_showsErrorMessage() = runTest {
        viewModel.onEmailChanged("test@skycast.com")
        viewModel.onPasswordChanged("password123")
        viewModel.onConfirmPasswordChanged("password123")
        
        whenever(authRepository.register("test@skycast.com", "password123"))
            .thenReturn(Result.failure(Exception("Email is already registered")))
            
        var successCalled = false
        viewModel.register { successCalled = true }
        
        advanceUntilIdle()
        
        assertFalse(successCalled)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Email is already registered", viewModel.uiState.value.registerError)
    }
}
