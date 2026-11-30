package com.example.proyecto_final_eventia.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_final_eventia.domain.repository.AuthRepository
import com.example.proyecto_final_eventia.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

internal const val SPLASH_ANIMATION_DURATION_MS = 2000L

// Decide el destino inicial según exista o no una sesión guardada.
internal fun destinationForToken(token: String?): String =
    if (token != null) Screen.MAIN else Screen.LOGIN

// Lee el token y espera el tiempo de la intro antes de publicar la ruta inicial.
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _destination = MutableStateFlow<String?>(null)
    val destination: StateFlow<String?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            val token = authRepository.token.first()
            delay(SPLASH_ANIMATION_DURATION_MS)
            _destination.value = destinationForToken(token)
        }
    }
}
