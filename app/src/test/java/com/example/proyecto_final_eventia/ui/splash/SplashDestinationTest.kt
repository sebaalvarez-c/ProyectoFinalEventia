package com.example.proyecto_final_eventia.ui.splash

import com.example.proyecto_final_eventia.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Test

class SplashDestinationTest {
    @Test
    fun sendsExistingSessionToMainAndMissingSessionToLogin() {
        assertEquals(Screen.MAIN, destinationForToken("token"))
        assertEquals(Screen.LOGIN, destinationForToken(null))
    }
}
