package com.example.proyecto_final_eventia.data.repository

import com.example.proyecto_final_eventia.data.local.dao.EventCacheDao
import com.example.proyecto_final_eventia.data.local.dao.FavoriteDao
import com.example.proyecto_final_eventia.data.local.entity.toDomain
import com.example.proyecto_final_eventia.data.local.entity.toFavoriteEntity
import com.example.proyecto_final_eventia.data.remote.api.EventiaApi
import com.example.proyecto_final_eventia.data.remote.dto.toCacheEntity
import com.example.proyecto_final_eventia.data.remote.dto.toDomain
import com.example.proyecto_final_eventia.domain.model.Category
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.repository.EventRepository as EventRepositoryContract
import com.example.proyecto_final_eventia.domain.repository.EventDetailResult
import com.example.proyecto_final_eventia.domain.repository.EventsResult
import com.example.proyecto_final_eventia.util.NetworkMonitor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

// Prioriza el catálogo cacheado; si falta, intenta recuperar el evento desde Favoritos.
internal fun resolveOfflineEvent(cached: Event?, favorite: Event?): Event? = cached ?: favorite
// Solo los fallos de conexión habilitan la caché; un HTTP 5xx debe mostrarse como error.
// Solo un fallo de red habilita caché; los errores HTTP siguen siendo errores visibles.
internal fun shouldUseOfflineCache(failure: Throwable): Boolean = failure is IOException

// Coordina API, Room y estado de red para las operaciones de eventos.
@Singleton
class EventRepositoryImpl @Inject constructor(
    private val api: EventiaApi,
    private val eventCacheDao: EventCacheDao,
    private val favoriteDao: FavoriteDao,
    private val networkMonitor: NetworkMonitor
) : EventRepositoryContract {
    // Pide el catálogo y lo cachea; ante falta de red filtra los datos locales.
    override fun getEvents(query: String?, categoryId: Int?): Flow<EventsResult> = flow {
        if (networkMonitor.isOnline()) {
            try {
                val dtos = api.getEvents(query, categoryId)
                if (query == null && categoryId == null) {
                    eventCacheDao.replaceAll(dtos.map { it.toCacheEntity() })
                }
                emit(EventsResult(events = dtos.map { it.toDomain() }, isOffline = false))
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (!shouldUseOfflineCache(e)) throw e
                val cached = eventCacheDao.getAllOnce()
                val cachedAt = eventCacheDao.getLastCacheTime()
                if (cached.isNotEmpty()) {
                    val filtered = filterLocally(cached.map { it.toDomain() }, query, categoryId)
                    emit(EventsResult(events = filtered, isOffline = true, cachedAt = cachedAt))
                } else {
                    throw e
                }
            }
        } else {
            val cached = eventCacheDao.getAllOnce()
            val cachedAt = eventCacheDao.getLastCacheTime()
            val filtered = filterLocally(cached.map { it.toDomain() }, query, categoryId)
            emit(EventsResult(events = filtered, isOffline = true, cachedAt = cachedAt))
        }
    }
    // Aplica búsqueda por nombre y categoría sobre la copia guardada en Room.
    private fun filterLocally(
        events: List<Event>,
        query: String?,
        categoryId: Int?
    ): List<Event> {
        return events.filter { event ->
            val matchesQuery = query.isNullOrBlank() ||
                event.title.contains(query, ignoreCase = true)
            val matchesCategory = categoryId == null || event.category.id == categoryId
            matchesQuery && matchesCategory
        }
    }
    // Usa la API en línea y recurre a caché/favorito solo ante un fallo de conexión.
    override suspend fun getEventById(id: Int): Result<EventDetailResult> {
        if (!networkMonitor.isOnline()) {
            return getOfflineEvent(id).map { EventDetailResult(it, isOffline = true) }
        }
        // Si falla la red, el detalle usa caché local; los errores HTTP del servidor se conservan.
        return runCatching { EventDetailResult(api.getEvent(id).toDomain()) }.recoverCatching { error ->
            if (!shouldUseOfflineCache(error)) throw error
            EventDetailResult(getOfflineEvent(id).getOrElse { throw error }, isOffline = true)
        }
    }

    private suspend fun getOfflineEvent(id: Int): Result<Event> = runCatching {
        val cached = eventCacheDao.getAllOnce().firstOrNull { it.id == id }?.toDomain()
        val favorite = favoriteDao.getById(id)?.toDomain()
        resolveOfflineEvent(cached, favorite)
            ?: throw java.io.IOException("El evento no está guardado en el dispositivo.")
    }
    // Estas operaciones cambian datos del servidor y por eso requieren conexión.
    override suspend fun attendEvent(id: Int): Result<Event> = runCatching {
        api.attendEvent(id).toDomain()
    }

    override suspend fun cancelAttendance(id: Int): Result<Event> = runCatching {
        api.cancelAttendance(id).toDomain()
    }

    override suspend fun getMyAttendances(): Result<List<Event>> = runCatching {
        api.getMyAttendances().map { it.toDomain() }
    }

    override suspend fun getCategories(): Result<List<Category>> = runCatching {
        api.getCategories().map { it.toDomain() }
    }
    // Los favoritos se leen de Room como un flujo que actualiza la UI al instante.
    override fun getFavorites(): Flow<List<Event>> =
        favoriteDao.getAll().map { list -> list.map { it.toDomain() } }
    // Si ya está guardado lo borra; si no, inserta la copia local del evento.
    override suspend fun toggleFavorite(event: Event) {
        val existing = favoriteDao.getById(event.id)
        if (existing != null) {
            favoriteDao.deleteById(event.id)
        } else {
            favoriteDao.insert(event.toFavoriteEntity())
        }
    }

    override fun isFavorite(eventId: Int): Flow<Boolean> = favoriteDao.isFavorite(eventId)
}
