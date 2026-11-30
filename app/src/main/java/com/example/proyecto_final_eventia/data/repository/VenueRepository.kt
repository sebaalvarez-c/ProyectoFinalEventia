package com.example.proyecto_final_eventia.data.repository

import com.example.proyecto_final_eventia.data.remote.api.EventiaApi
import com.example.proyecto_final_eventia.data.remote.dto.toDomain
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.model.Venue
import com.example.proyecto_final_eventia.domain.repository.VenueRepository as VenueRepositoryContract
import javax.inject.Inject
import javax.inject.Singleton

// Implementa las consultas de lugares usando los endpoints de EventiaApi.
@Singleton
class VenueRepositoryImpl @Inject constructor(
    private val api: EventiaApi
) : VenueRepositoryContract {

    override suspend fun getVenues(): Result<List<Venue>> = runCatching {
        api.getVenues().map { it.toDomain() }
    }

    override suspend fun getVenueById(id: Int): Result<Venue> = runCatching {
        api.getVenue(id).toDomain()
    }

    override suspend fun getVenueEvents(venueId: Int): Result<List<Event>> = runCatching {
        api.getVenueEvents(venueId).map { it.toDomain() }
    }
}
