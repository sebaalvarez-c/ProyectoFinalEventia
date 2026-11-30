package com.example.proyecto_final_eventia.ui.eventdetail

import com.example.proyecto_final_eventia.domain.model.Category
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.model.VenueSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class EventDetailPresentationTest {
    @Test
    fun offlineFavoriteShowsSavedSummaryAndHidesUnknownCapacity() {
        val event = Event(
            id = 7, title = "Evento", summary = "Resumen guardado", description = null,
            startsAt = "2026-12-01T18:00:00-04:00", category = Category(1, "Arte"),
            imageUrl = null, venue = VenueSummary(1, "Lugar", "Calle", null, null),
            capacity = 0, availableSpots = 0, isAttending = null
        )

        assertEquals("Resumen guardado", eventDescriptionForDisplay(event))
        assertEquals("Cupos no disponibles sin conexión", eventCapacityLabel(event, isOffline = true))
    }
}
