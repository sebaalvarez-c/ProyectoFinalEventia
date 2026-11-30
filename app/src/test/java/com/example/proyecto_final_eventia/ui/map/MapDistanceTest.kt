package com.example.proyecto_final_eventia.ui.map

import org.junit.Assert.assertEquals
import org.junit.Test

class MapDistanceTest {
    @Test
    fun `calculates distance in kilometers between nearby coordinates`() {
        assertEquals(1.11, distanceBetweenKm(0.0, 0.0, 0.0, 0.01), 0.02)
    }
}
