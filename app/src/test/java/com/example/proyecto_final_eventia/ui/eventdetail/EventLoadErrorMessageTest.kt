package com.example.proyecto_final_eventia.ui.eventdetail

import org.junit.Assert.assertEquals
import org.junit.Test

class EventLoadErrorMessageTest {
    @Test
    fun explainsWhenEventWasRemovedFromServer() {
        assertEquals("Este evento ya no está disponible.", eventLoadErrorMessage(404))
    }

    @Test
    fun keepsRetryableMessageForOtherErrors() {
        assertEquals("No se pudo cargar el evento. Intentá de nuevo.", eventLoadErrorMessage(503))
    }
}
