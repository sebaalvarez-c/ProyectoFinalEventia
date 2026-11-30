package com.example.proyecto_final_eventia.ui.map

import com.example.proyecto_final_eventia.domain.model.Category
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.model.VenueSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class MapEventFilterTest {
    private val category = Category(1, "Música")
    private fun event(id: Int, categoryId: Int = 1, lat: Double? = 0.0, lng: Double? = 0.0) = Event(
        id = id, title = "Evento $id", summary = "", description = null,
        startsAt = "2026-12-01T19:00:00Z", category = Category(categoryId, "Categoría $categoryId"),
        imageUrl = null, venue = VenueSummary(id, "Lugar $id", "Dirección", lat, lng),
        capacity = 20, availableSpots = 20, isAttending = false
    )

    @Test fun keepsOnlyEventsWithValidVenueCoordinates() {
        assertEquals(listOf(1), filterMappableEvents(listOf(event(1), event(2, lat = null), event(3, lng = null))).map { it.id })
    }

    @Test fun excludesOutOfRangeCoordinatesAndAcceptsBoundaries() {
        val events = listOf(event(1, lat = -90.0, lng = -180.0), event(2, lat = 90.0, lng = 180.0), event(3, lat = 90.01), event(4, lng = -180.01))
        assertEquals(listOf(1, 2), filterMappableEvents(events).map { it.id })
    }

    @Test fun filtersMappableEventsByCategory() {
        assertEquals(listOf(2), filterMappableEvents(listOf(event(1), event(2, categoryId = 2)), 2).map { it.id })
    }
}
