package com.example.proyecto_final_eventia

import android.app.Application
import android.net.http.HttpResponseCache
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration
import java.io.File

// Configura Hilt y la caché de teselas de OpenStreetMap al iniciar la app.
@HiltAndroidApp
class EventiaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // El caché HTTP aplica las cabeceras del servidor y revalida tiles vencidos sin precargarlos.
        Configuration.getInstance().apply {
            userAgentValue = "Eventia Android ($packageName)"
            tileFileSystemCacheMaxBytes = HTTP_CACHE_SIZE_BYTES
            tileFileSystemCacheTrimBytes = HTTP_CACHE_TRIM_BYTES
        }
        if (HttpResponseCache.getInstalled() == null) {
            runCatching { HttpResponseCache.install(File(cacheDir, "osm-http-cache"), HTTP_CACHE_SIZE_BYTES) }
                .onFailure { Log.w(TAG, "No se pudo activar el caché HTTP de mapas", it) }
        }
    }

    private companion object {
        const val TAG = "EventiaApplication"
        const val HTTP_CACHE_SIZE_BYTES = 64L * 1024 * 1024
        const val HTTP_CACHE_TRIM_BYTES = 48L * 1024 * 1024
    }
}
