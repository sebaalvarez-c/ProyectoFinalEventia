package com.example.proyecto_final_eventia.ui.eventdetail

import org.junit.Assert.assertEquals
import org.junit.Test

class AttendanceFailureMessageTest {
    @Test
    fun showsServerConflictMessageForHttp409() {
        assertEquals("No quedan cupos", attendanceFailureMessage(409, "No quedan cupos"))
    }

    @Test
    fun explainsConflictWhenServerMessageIsMissing() {
        assertEquals(
            "No hay cupos disponibles o ya estás inscripto.",
            attendanceFailureMessage(409, null)
        )
    }

    @Test
    fun usesFallbackWhenParserHasNoServerMessage() {
        assertEquals(
            "No hay cupos disponibles o ya estás inscripto.",
            attendanceFailureMessage(409, "Error inesperado. Intentá de nuevo.")
        )
    }

    @Test
    fun explainsThatCancellationConflictNeedsRefresh() {
        assertEquals(
            "La inscripción cambió. Actualizá el detalle e intentá de nuevo.",
            attendanceFailureMessage(409, null, isCancellation = true)
        )
    }
}
