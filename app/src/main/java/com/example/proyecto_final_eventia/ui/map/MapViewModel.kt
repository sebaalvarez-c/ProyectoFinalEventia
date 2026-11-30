package com.example.proyecto_final_eventia.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_final_eventia.domain.repository.EventRepository
import com.example.proyecto_final_eventia.domain.model.Category
import com.example.proyecto_final_eventia.domain.model.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Cámara del mapa: centro geográfico y nivel de zoom actual.
data class MapViewport(val latitude: Double, val longitude: Double, val zoom: Double)
// Coordenadas actuales del dispositivo, usadas para centrar y ordenar eventos cercanos.
data class UserMapLocation(val latitude: Double, val longitude: Double)

// Estado de mapa consumido por Compose: eventos, filtros, ubicación y selección.
data class MapUiState(
    val events: List<Event> = emptyList(),
    val filteredEvents: List<Event> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val selectedEvent: Event? = null,
    val viewport: MapViewport? = null,
    val userLocation: UserMapLocation? = null,
    val locationMessage: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

internal fun MapUiState.withViewport(viewport: MapViewport): MapUiState = copy(viewport = viewport)

// Carga eventos y categorías y conserva la selección y ubicación del mapa.
@HiltViewModel
class MapViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadData()
    }
    // Recarga categorías y eventos; conserva filtros de mapa en el estado.
    fun loadData() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching { eventRepository.getCategories() }
                .getOrNull()?.onSuccess { categories ->
                    _uiState.value = _uiState.value.copy(categories = categories)
                }
            try {
                eventRepository.getEvents().collect { result ->
                    val state = _uiState.value
                    val filtered = filterMappableEvents(result.events, state.selectedCategory?.id)
                    _uiState.value = state.copy(
                        events = result.events,
                        filteredEvents = filtered,
                        selectedEvent = state.selectedEvent?.takeIf { selected -> filtered.any { it.id == selected.id } },
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "No se pudieron cargar los eventos."
                )
            }
        }
    }

    fun onCategorySelected(category: Category?) {
        val state = _uiState.value
        val filtered = filterMappableEvents(state.events, category?.id)
        _uiState.value = state.copy(
            selectedCategory = category,
            filteredEvents = filtered,
            selectedEvent = state.selectedEvent?.takeIf { selected -> filtered.any { it.id == selected.id } }
        )
    }

    fun onEventSelected(event: Event?) {
        _uiState.value = _uiState.value.copy(selectedEvent = event)
    }

    fun onViewportChanged(viewport: MapViewport) {
        _uiState.value = _uiState.value.withViewport(viewport)
    }
    // Centra la cámara cerca de la persona y permite ordenar eventos por distancia.
    fun onUserLocationFound(latitude: Double, longitude: Double) {
        _uiState.value = _uiState.value.copy(
            userLocation = UserMapLocation(latitude, longitude),
            viewport = MapViewport(latitude, longitude, 14.0),
            locationMessage = null
        )
    }

    fun onLocationUnavailable(message: String) {
        _uiState.value = _uiState.value.copy(locationMessage = message)
    }
}
