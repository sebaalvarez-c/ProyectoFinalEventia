package com.example.proyecto_final_eventia.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.model.User
import com.example.proyecto_final_eventia.domain.repository.AuthRepository
import com.example.proyecto_final_eventia.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val upcomingEvents: List<Event> = emptyList(),
    val pastEvents: List<Event> = emptyList(),
    val selectedTab: Int = 0,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                val isLoggedIn = user != null
                _uiState.value = _uiState.value.copy(user = user, isLoggedIn = isLoggedIn)
                if (isLoggedIn) loadAttendances()
            }
        }
    }

    fun loadAttendances() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            eventRepository.getMyAttendances()
                .onSuccess { events ->
                    val now = OffsetDateTime.now()
                    val upcoming = events.filter { event ->
                        runCatching { OffsetDateTime.parse(event.startsAt).isAfter(now) }.getOrDefault(true)
                    }
                    val past = events.filter { event ->
                        runCatching { OffsetDateTime.parse(event.startsAt).isBefore(now) }.getOrDefault(false)
                    }
                    _uiState.value = _uiState.value.copy(
                        upcomingEvents = upcoming,
                        pastEvents = past,
                        isLoading = false
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "No se pudieron cargar tus inscripciones."
                    )
                }
        }
    }

    fun onTabSelected(tab: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = ProfileUiState()
        }
    }
}
