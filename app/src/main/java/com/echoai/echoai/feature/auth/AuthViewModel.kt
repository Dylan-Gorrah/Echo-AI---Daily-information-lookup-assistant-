package com.echoai.echoai.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.echoai.echoai.data.SupabaseClientProvider
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.gotrue.providers.email.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val mode: AuthMode = AuthMode.Login,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

enum class AuthMode { Login, SignUp }

class AuthViewModel : ViewModel() {

    private val supabase = SupabaseClientProvider.client

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun updateEmail(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null, successMessage = null) }
    }

    fun updatePassword(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null, successMessage = null) }
    }

    fun toggleMode() {
        _uiState.update {
            it.copy(
                mode = if (it.mode == AuthMode.Login) AuthMode.SignUp else AuthMode.Login,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun submit() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.length < 6) {
            _uiState.update {
                it.copy(errorMessage = "Enter a valid email and a password with 6+ characters.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val auth: GoTrue = supabase.auth
                when (state.mode) {
                    AuthMode.Login -> {
                        auth.signInWith(Email) {
                            email = state.email
                            password = state.password
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Welcome back, ${state.email}!"
                            )
                        }
                    }

                    AuthMode.SignUp -> {
                        auth.signUpWith(Email) {
                            email = state.email
                            password = state.password
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Account created! Check ${state.email} for the confirmation email."
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Something went wrong. Please try again."
                    )
                }
            }
        }
    }
}
