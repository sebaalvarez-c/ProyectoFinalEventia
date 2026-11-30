package com.example.proyecto_final_eventia.domain.repository

import com.example.proyecto_final_eventia.domain.model.Category
import com.example.proyecto_final_eventia.domain.model.Event
import kotlinx.coroutines.flow.Flow

// Resultado del catálogo, con datos de caché cuando la respuesta es sin conexión.
data class EventsResult(
    val events: List<Event>,
    val isOffline: Boolean = false,
    val cachedAt: Long? = null
)

// Resultado del detalle e indicador de si se obtuvo desde la caché.
data class EventDetailResult(
    val event: Event,
    val isOffline: Boolean = false
)

// Operaciones que la app necesita para eventos, inscripciones y favoritos.
interface EventRepository {
    fun getEvents(query: String? = null, categoryId: Int? = null): Flow<EventsResult>
    suspend fun getEventById(id: Int): Result<EventDetailResult>
    suspend fun attendEvent(id: Int): Result<Event>
    suspend fun cancelAttendance(id: Int): Result<Event>
    suspend fun getMyAttendances(): Result<List<Event>>
    suspend fun getCategories(): Result<List<Category>>
    fun getFavorites(): Flow<List<Event>>
    suspend fun toggleFavorite(event: Event)
    fun isFavorite(eventId: Int): Flow<Boolean>
}
