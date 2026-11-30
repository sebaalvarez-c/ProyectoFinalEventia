package com.example.proyecto_final_eventia

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.proyecto_final_eventia.ui.map.OSM_TILE_SOURCE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OsmTilePolicyTest {
    @Test
    fun limitsRequestsToVisibleTilesAndIdentifiesTheApp() {
        val policy = OSM_TILE_SOURCE.tileSourcePolicy

        assertEquals(2, policy.maxConcurrent)
        assertFalse(policy.acceptsBulkDownload())
        assertFalse(policy.acceptsPreventive())
        assertTrue(policy.acceptsUserAgent("Eventia Android (com.example.proyecto_final_eventia)"))
    }
}
