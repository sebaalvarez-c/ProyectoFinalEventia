package com.example.proyecto_final_eventia.ui.map

import org.junit.Assert.assertEquals
import org.junit.Test

class MapViewportStateTest {
    @Test
    fun keepsCameraCenterAndZoomInUiState() {
        val viewport = MapViewport(latitude = -17.39, longitude = -66.16, zoom = 15.5)

        val updated = MapUiState().withViewport(viewport)

        assertEquals(viewport, updated.viewport)
    }
}
