package com.example.proyecto_final_eventia

import android.content.ContextWrapper
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.proyecto_final_eventia.ui.components.openMapDirections
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MapDirectionsFallbackTest {
    @Test
    fun reportsWhenNoMapActivityCanHandleDirections() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val noMapHandler = object : ContextWrapper(appContext) {
            override fun startActivity(intent: Intent) {
                throw ActivityNotFoundException()
            }
        }

        assertFalse(openMapDirections(noMapHandler, -17.39, -66.16, "Plaza Principal"))
    }
}
