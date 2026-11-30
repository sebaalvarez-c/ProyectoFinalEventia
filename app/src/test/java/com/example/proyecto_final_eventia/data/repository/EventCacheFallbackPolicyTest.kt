package com.example.proyecto_final_eventia.data.repository

import java.io.IOException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class EventCacheFallbackPolicyTest {
    @Test
    fun usesCacheForNetworkIoFailure() {
        assertTrue(shouldUseOfflineCache(IOException("network unavailable")))
    }

    @Test
    fun keepsServerErrorsVisibleInsteadOfCallingThemOffline() {
        val serverError = HttpException(Response.error<Any>(503, "unavailable".toResponseBody()))

        assertFalse(shouldUseOfflineCache(serverError))
    }
}
