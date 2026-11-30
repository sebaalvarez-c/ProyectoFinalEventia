package com.example.proyecto_final_eventia.data.repository

import com.example.proyecto_final_eventia.domain.model.Category
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.model.VenueSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OfflineEventFallbackTest {
    @Test
    fun prefersCatalogCacheForRicherOfflineDetail() {
        val cached = sampleEvent(summary = "Cache completo", availableSpots = 4)
        val favorite = sampleEvent(summary = "Favorito guardado", availableSpots = 0)

        assertEquals(cached, resolveOfflineEvent(cached, favorite))
    }

    @Test
    fun opensSavedFavoriteWhenCatalogCacheDoesNotContainEvent() {
        val favorite = sampleEvent(summary = "Solo favorito", availableSpots = 0)

        assertEquals(favorite, resolveOfflineEvent(null, favorite))
    }

    @Test
    fun returnsNoEventWhenNeitherLocalSourceContainsIt() {
        assertNull(resolveOfflineEvent(null, null))
    }

    private fun sampleEvent(summary: String, availableSpots: Int) = Event(
        id = 7,
        title = "Evento guardado",
        summary = summary,
        description = null,
        startsAt = "2026-12-01T18:00:00-04:00",
        category = Category(1, "Arte"),
        imageUrl = null,
        venue = VenueSummary(1, "Casa", "Calle 1", null, null),
        capacity = 20,
        availableSpots = availableSpots,
        isAttending = null
    )
}
