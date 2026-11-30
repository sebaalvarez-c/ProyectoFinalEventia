package com.example.proyecto_final_eventia.ui.eventdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.repository.AuthRepository
import com.example.proyecto_final_eventia.domain.repository.EventRepository
import com.example.proyecto_final_eventia.ui.auth.parseError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

// Estado del detalle: evento, favorito, sesión, conexión, carga e inscripción.
data class EventDetailUiState(
    val event: Event? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val isAttending: Boolean = false,
    val isOffline: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val attendanceMessage: String? = null
)

// Convierte conflictos y fallos HTTP de inscripción en mensajes claros.
internal fun attendanceFailureMessage(
    httpCode: Int?,
    serverMessage: String?,
    isCancellation: Boolean = false
): String {
    val message = serverMessage
        ?.takeIf(String::isNotBlank)
        ?.takeUnless { it == "Error inesperado. Intentá de nuevo." }

    return when {
        httpCode == 409 && isCancellation -> message
            ?: "La inscripción cambió. Actualizá el detalle e intentá de nuevo."
        httpCode == 409 -> message ?: "No hay cupos disponibles o ya estás inscripto."
        httpCode == 400 -> message ?: "No hay lugares disponibles."
        isCancellation -> message ?: "No se pudo cancelar la inscripción."
        else -> message ?: "No se pudo completar la inscripción."
    }
}

internal fun eventLoadErrorMessage(httpCode: Int?): String =
    if (httpCode == 404) "Este evento ya no está disponible."
    else "No se pudo cargar el evento. Intentá de nuevo."

// Carga el evento, observa sesión/favorito y coordina inscripción y cancelación.
@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val eventRepository: EventRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val eventId: Int = checkNotNull(savedStateHandle["eventId"])

    private val _uiState = MutableStateFlow(EventDetailUiState())
    val uiState: StateFlow<EventDetailUiState> = _uiState.asStateFlow()

    init {
        checkAuth()
        loadEvent()
        observeFavorite()
    }

    private fun checkAuth() {
        viewModelScope.launch {
            authRepository.token.collect { token ->
                _uiState.value = _uiState.value.copy(isLoggedIn = token != null)
            }
        }
    }

    fun retryLoadEvent() = loadEvent()
    // Busca el evento; el repositorio decide API o caché según conexión.
    private fun loadEvent() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            eventRepository.getEventById(eventId)
                .onSuccess { result ->
                    _uiState.value = _uiState.value.copy(
                        event = result.event,
                        isLoading = false,
                        isAttending = result.event.isAttending == true,
                        isOffline = result.isOffline
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = eventLoadErrorMessage((error as? HttpException)?.code())
                    )
                }
        }
    }

    private fun observeFavorite() {
        viewModelScope.launch {
            eventRepository.isFavorite(eventId).collect { fav ->
                _uiState.value = _uiState.value.copy(isFavorite = fav)
            }
        }
    }

    fun toggleFavorite() {
        val event = _uiState.value.event ?: return
        viewModelScope.launch { eventRepository.toggleFavorite(event) }
    }
    // Pide la inscripción al repositorio y actualiza cupos/confirmación en pantalla.
    fun attendEvent() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, attendanceMessage = null)
            eventRepository.attendEvent(eventId)
                .onSuccess { updated ->
                    _uiState.value = _uiState.value.copy(
                        event = updated,
                        isLoading = false,
                        isAttending = true,
                        attendanceMessage = "¡Inscripción confirmada!"
                    )
                }
                .onFailure { e ->
                    val code = (e as? HttpException)?.code()
                    val message = attendanceFailureMessage(code, parseError(e).generalMessage)
                    _uiState.value = _uiState.value.copy(isLoading = false, attendanceMessage = message)
                    // Un 409 puede cambiar los cupos en el servidor; sincroniza el detalle tras avisar.
                    if (code == 409) loadEvent()
                }
        }
    }
    // Solicita cancelar la inscripción y refleja el resultado en el detalle.
    fun cancelAttendance() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, attendanceMessage = null)
            eventRepository.cancelAttendance(eventId)
                .onSuccess { updated ->
                    _uiState.value = _uiState.value.copy(
                        event = updated,
                        isLoading = false,
                        isAttending = false,
                        attendanceMessage = "Inscripción cancelada."
                    )
                }
                .onFailure { e ->
                    val message = attendanceFailureMessage(
                        (e as? HttpException)?.code(),
                        parseError(e).generalMessage,
                        isCancellation = true
                    )
                    _uiState.value = _uiState.value.copy(isLoading = false, attendanceMessage = message)
                    if (e is HttpException && e.code() == 409) loadEvent()
                }
        }
    }

    fun clearAttendanceMessage() {
        _uiState.value = _uiState.value.copy(attendanceMessage = null)
    }
}
