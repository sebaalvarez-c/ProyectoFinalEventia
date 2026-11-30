package com.example.proyecto_final_eventia.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estado de la lista y del aviso que permite deshacer un favorito quitado.
data class FavoritesUiState(
    val favorites: List<Event> = emptyList(),
    val lastRemoved: Event? = null,
    val showUndo: Boolean = false
)

// Observa Room y traduce acciones de agregar, quitar y deshacer favoritos.
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState

    val favoriteIds: StateFlow<Set<Int>> = eventRepository.getFavorites()
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    init {
        viewModelScope.launch {
            eventRepository.getFavorites().collect { favorites ->
                _uiState.value = _uiState.value.copy(favorites = favorites)
            }
        }
    }
    // Guarda el evento quitado por si la persona elige deshacer la acción.
    fun toggleFavorite(event: Event) {
        viewModelScope.launch {
            val wasFavorite = event.id in favoriteIds.value
            if (wasFavorite) {
                _uiState.value = _uiState.value.copy(lastRemoved = event, showUndo = true)
            }
            eventRepository.toggleFavorite(event)
        }
    }
    // Restaura en Room el último evento quitado de Favoritos.
    fun undoRemove() {
        val event = _uiState.value.lastRemoved ?: return
        viewModelScope.launch {
            eventRepository.toggleFavorite(event)
            _uiState.value = _uiState.value.copy(lastRemoved = null, showUndo = false)
        }
    }

    fun dismissUndo() {
        _uiState.value = _uiState.value.copy(lastRemoved = null, showUndo = false)
    }
}
