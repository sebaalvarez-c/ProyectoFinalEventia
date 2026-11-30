package com.example.proyecto_final_eventia.ui.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginValidationTest {
    @Test
    fun rejectsMalformedEmailBeforeSendingLogin() {
        assertEquals(mapOf("email" to "Ingresá un correo válido."), validateLoginCredentials("ana@eventia", "eventia123"))
    }

    @Test
    fun rejectsPasswordShorterThanEightCharacters() {
        assertEquals(mapOf("password" to "La contraseña debe tener al menos 8 caracteres."), validateLoginCredentials("ana@eventia.test", "1234567"))
    }

    @Test
    fun acceptsValidCredentials() {
        assertTrue(validateLoginCredentials("ana@eventia.test", "eventia123").isEmpty())
    }
}
