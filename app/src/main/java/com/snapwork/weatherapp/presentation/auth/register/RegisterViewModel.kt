package com.snapwork.weatherapp.presentation.auth.register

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
 * UI State for the Register screen, kept fully immutable.
 */
data class RegisterUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val registerError: String? = null
)

/**
 * ViewModel managing Registration Screen inputs, validations, and user accounts creation.
 */
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, registerError = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, registerError = null) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null, registerError = null) }
    }

    fun onPasswordVisibilityToggled() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun register(onSuccess: () -> Unit) {
        if (!validateInputs()) return

        _uiState.update { it.copy(isLoading = true, registerError = null) }

        viewModelScope.launch {
            val result = authRepository.register(
                email = _uiState.value.email,
                password = _uiState.value.password
            )
            
            _uiState.update { it.copy(isLoading = false) }
            
            result.fold(
                onSuccess = {
                    onSuccess()
                },
                onFailure = { exception ->
                    _uiState.update { it.copy(registerError = exception.message ?: "Registration failed") }
                }
            )
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        val confirmPassword = _uiState.value.confirmPassword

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

        val confirmPasswordError = when {
            confirmPassword.isEmpty() -> {
                isValid = false
                "Please confirm your password"
            }
            password != confirmPassword -> {
                isValid = false
                "Passwords do not match"
            }
            else -> null
        }

        _uiState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError
            )
        }
        return isValid
    }
}
