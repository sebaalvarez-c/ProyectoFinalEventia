package com.example.proyecto_final_eventia

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.proyecto_final_eventia.data.local.EventiaDatabase
import com.example.proyecto_final_eventia.data.local.entity.EventCacheEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EventCacheDaoTest {
    @Test
    fun replacingCatalogCachePublishesOnlyTheNewSnapshot() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, EventiaDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = database.eventCacheDao()
            dao.insertAll(listOf(sampleCacheEvent(id = 1)))

            dao.replaceAll(listOf(sampleCacheEvent(id = 2)))

            assertEquals(listOf(2), dao.getAllOnce().map { it.id })
        } finally {
            database.close()
        }
    }

    private fun sampleCacheEvent(id: Int) = EventCacheEntity(
        id = id, title = "Evento $id", summary = "Resumen", startsAt = "2026-12-01T18:00:00-04:00",
        categoryId = 1, categoryName = "Arte", imageUrl = null, venueId = 1,
        venueName = "Casa", venueAddress = "Calle", venueLat = null, venueLng = null,
        capacity = 10, availableSpots = 10
    )
}
