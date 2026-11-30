package com.example.proyecto_final_eventia.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MapDirectionsTest {
    @Test fun buildsGeoUriForValidCoordinates() {
        assertEquals("geo:0.0,0.0?q=0.0,0.0(Plaza%20Central)", buildDirectionsUri(0.0, 0.0, "Plaza Central"))
    }
    @Test fun escapesPlaceName() {
        assertEquals("geo:1.0,2.0?q=1.0,2.0(Centro%20C%C3%ADvico)", buildDirectionsUri(1.0, 2.0, "Centro Cívico"))
    }
    @Test fun rejectsInvalidCoordinates() {
        assertNull(buildDirectionsUri(91.0, 0.0, "Lugar"))
    }
}

