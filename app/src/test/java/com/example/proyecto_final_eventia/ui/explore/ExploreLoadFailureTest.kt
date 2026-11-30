package com.example.proyecto_final_eventia.ui.explore

import com.example.proyecto_final_eventia.domain.model.Category
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.model.VenueSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExploreLoadFailureTest {
    @Test
    fun successfulVenueRetryClearsPreviousError() {
        val venue = com.example.proyecto_final_eventia.domain.model.Venue(
            id = 1, name = "Sala", address = "Calle 1", description = null,
            openingHours = null, imageUrl = null, lat = null, lng = null,
            upcomingEventsCount = null
        )
        val failed = ExploreUiState(isLoadingVenues = true, venuesError = "Sin conexión")

        val recovered = failed.onVenueLoadSuccess(listOf(venue))

        assertEquals(listOf(venue), recovered.venues)
        assertEquals(false, recovered.isLoadingVenues)
        assertNull(recovered.venuesError)
    }

    @Test
    fun keepsExistingEventsAndSurfacesNonBlockingRefreshError() {
        val existing = sampleEvent()
        val next = ExploreUiState(events = listOf(existing), isLoadingEvents = true)

        val failed = next.onEventLoadFailure("No hay conexión")

        assertEquals(listOf(existing), failed.events)
        assertEquals(false, failed.isLoadingEvents)
        assertNull(failed.eventsError)
        assertEquals("No hay conexión", failed.refreshError)
    }

    @Test
    fun usesBlockingErrorWhenThereIsNoCachedEvent() {
        val failed = ExploreUiState(isLoadingEvents = true).onEventLoadFailure("Sin conexión")

        assertEquals("Sin conexión", failed.eventsError)
        assertNull(failed.refreshError)
    }

    private fun sampleEvent() = Event(
        id = 1,
        title = "Evento guardado",
        summary = "Resumen",
        description = null,
        startsAt = "2026-12-01T18:00:00-04:00",
        category = Category(1, "Arte"),
        imageUrl = null,
        venue = VenueSummary(1, "Casa", "Calle 1", null, null),
        capacity = 20,
        availableSpots = 10,
        isAttending = null
    )
}
