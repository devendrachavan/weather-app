package com.snapwork.weatherapp.data.repository

import com.snapwork.weatherapp.data.local.SessionManager
import kotlinx.coroutines.flow.Flow

/**
 * Handles user authentication business logic, including registration, login, and sessions.
 */
interface AuthRepository {
    suspend fun register(email: String, password: String): Result<Unit>
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun logout()
    fun isLoggedIn(): Flow<Boolean>
    fun getLoggedInEmail(): Flow<String?>
}

class AuthRepositoryImpl(
    private val sessionManager: SessionManager
) : AuthRepository {

    // Simple in-memory user registry for realistic mock validation
    private val registeredUsers = mutableMapOf<String, String>()

    init {
        // Pre-populate with a default test account for developer convenience
        registeredUsers["test@skycast.com"] = "password123"
    }

    override suspend fun register(email: String, password: String): Result<Unit> {
        val normalizedEmail = email.trim().lowercase()
        if (registeredUsers.containsKey(normalizedEmail)) {
            return Result.failure(Exception("Email is already registered"))
        }
        registeredUsers[normalizedEmail] = password
        return Result.success(Unit)
    }

    override suspend fun login(email: String, password: String): Result<Unit> {
        val normalizedEmail = email.trim().lowercase()
        val storedPassword = registeredUsers[normalizedEmail]
        
        return if (storedPassword != null && storedPassword == password) {
            sessionManager.saveSession(normalizedEmail)
            Result.success(Unit)
        } else {
            Result.failure(Exception("Invalid email or password"))
        }
    }

    override suspend fun logout() {
        sessionManager.clearSession()
    }

    override fun isLoggedIn(): Flow<Boolean> = sessionManager.isLoggedIn

    override fun getLoggedInEmail(): Flow<String?> = sessionManager.userEmail
}
