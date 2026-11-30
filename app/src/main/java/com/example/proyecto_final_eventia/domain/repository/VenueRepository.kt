package com.example.proyecto_final_eventia.domain.repository

import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.model.Venue

// Operaciones disponibles para listar lugares y consultar su detalle/eventos.
interface VenueRepository {
    suspend fun getVenues(): Result<List<Venue>>
    suspend fun getVenueById(id: Int): Result<Venue>
    suspend fun getVenueEvents(venueId: Int): Result<List<Event>>
}
