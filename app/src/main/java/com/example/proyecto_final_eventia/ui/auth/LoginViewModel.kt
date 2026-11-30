package com.example.proyecto_final_eventia.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_final_eventia.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estado que LoginScreen observa: campos, validaciones, carga y resultado.
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val success: Boolean = false
)

// Validación local antes de enviar correo y contraseña al repositorio.
internal fun validateLoginCredentials(email: String, password: String): Map<String, String> = buildMap {
    if (!isValidEmail(email)) put("email", "Ingresá un correo válido.")
    if (password.length < 8) put("password", "La contraseña debe tener al menos 8 caracteres.")
}

// Mantiene los campos del login, valida y delega autenticación al repositorio.
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, error = null, fieldErrors = emptyMap())
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, error = null, fieldErrors = emptyMap())
    }
    // Valida primero; luego llama a AuthRepository y publica éxito o error para la UI.
    fun login() {
        val state = _uiState.value
        val fieldErrors = validateLoginCredentials(state.email, state.password)
        if (fieldErrors.isNotEmpty()) {
            _uiState.value = state.copy(error = null, fieldErrors = fieldErrors)
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            authRepository.login(state.email.trim(), state.password)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isLoading = false, success = true)
                }
                .onFailure { e ->
                    val (generalError, fieldErrors) = parseError(e)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = generalError,
                        fieldErrors = fieldErrors
                    )
                }
        }
    }
}
