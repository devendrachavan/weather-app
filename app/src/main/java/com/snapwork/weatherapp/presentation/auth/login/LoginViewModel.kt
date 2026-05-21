package com.snapwork.weatherapp.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapwork.weatherapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.regex.Pattern
import javax.inject.Inject

/**
 * UI State for the Login screen, kept fully immutable.
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val loginError: String? = null
)

/**
 * ViewModel managing Login Screen inputs, validation, and session dispatching.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, loginError = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, loginError = null) }
    }

    fun onPasswordVisibilityToggled() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun login(onSuccess: () -> Unit) {
        if (!validateInputs()) return

        _uiState.update { it.copy(isLoading = true, loginError = null) }

        viewModelScope.launch {
            val result = authRepository.login(
                email = _uiState.value.email,
                password = _uiState.value.password
            )
            
            _uiState.update { it.copy(isLoading = false) }
            
            result.fold(
                onSuccess = {
                    onSuccess()
                },
                onFailure = { exception ->
                    _uiState.update { it.copy(loginError = exception.message ?: "Authentication failed") }
                }
            )
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password

        val emailError = when {
            email.isEmpty() -> {
                isValid = false
                "Email cannot be empty"
            }
            !com.snapwork.weatherapp.utils.Validator.isValidEmail(email) -> {
                isValid = false
                "Please enter a valid email address"
            }
            else -> null
        }

        val passwordError = when {
            password.isEmpty() -> {
                isValid = false
                "Password cannot be empty"
            }
            !com.snapwork.weatherapp.utils.Validator.isValidPassword(password) -> {
                isValid = false
                "Password must be at least 6 characters"
            }
            else -> null
        }

        _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
        return isValid
    }
}
