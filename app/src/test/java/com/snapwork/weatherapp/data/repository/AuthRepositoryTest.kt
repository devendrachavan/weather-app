package com.snapwork.weatherapp.data.repository

import com.snapwork.weatherapp.data.local.SessionManager
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever

/**
 * Unit tests for AuthRepositoryImpl, ensuring registration, login, logout, and session delegation are correct.
 */
class AuthRepositoryTest {

    private lateinit var sessionManager: SessionManager
    private lateinit var authRepository: AuthRepository

    @Before
    fun setUp() {
        sessionManager = mock(SessionManager::class.java)
        // Stub default flows to prevent null pointer exceptions during init and state checks
        whenever(sessionManager.isLoggedIn).thenReturn(flowOf(false))
        whenever(sessionManager.userEmail).thenReturn(flowOf(null))
        
        authRepository = AuthRepositoryImpl(sessionManager)
    }

    @Test
    fun register_succeeds_for_new_email() = runBlocking {
        val result = authRepository.register("newuser@skycast.com", "password123")
        assertTrue(result.isSuccess)
    }

    @Test
    fun register_fails_for_existing_email() = runBlocking {
        // test@skycast.com is pre-populated in init block of AuthRepositoryImpl
        val result = authRepository.register("test@skycast.com", "password123")
        assertTrue(result.isFailure)
        assertEquals("Email is already registered", result.exceptionOrNull()?.message)
    }

    @Test
    fun login_succeeds_with_correct_credentials_and_saves_session() = runBlocking {
        val result = authRepository.login("test@skycast.com", "password123")
        assertTrue(result.isSuccess)
        verify(sessionManager).saveSession("test@skycast.com")
    }

    @Test
    fun login_fails_with_incorrect_credentials() = runBlocking {
        val result = authRepository.login("test@skycast.com", "wrongpassword")
        assertTrue(result.isFailure)
        assertEquals("Invalid email or password", result.exceptionOrNull()?.message)
    }

    @Test
    fun logout_clears_session() = runBlocking {
        authRepository.logout()
        verify(sessionManager).clearSession()
    }
}
