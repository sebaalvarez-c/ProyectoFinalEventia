package com.example.proyecto_final_eventia.util

import java.time.ZoneId
import org.junit.Assert.assertTrue
import org.junit.Test

class DateFormatterTest {
    @Test
    fun convertsApiOffsetToSelectedLocalTimeZone() {
        val formatted = formatEventDate("2026-12-01T18:00:00Z", ZoneId.of("America/La_Paz"))

        assertTrue("La hora local debe convertirse a 14:00: $formatted", formatted.contains("14:00"))
    }
}
