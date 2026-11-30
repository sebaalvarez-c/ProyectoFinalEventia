package com.example.proyecto_final_eventia

import android.net.http.HttpResponseCache
import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.osmdroid.tileprovider.modules.TileDownloader
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.MapTileIndex
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.net.ServerSocket
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OsmHttpCacheTest {
    @Test
    fun revalidatesExpiredTileResponseWithEtag() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertNotNull(context.applicationContext)
        assertNotNull(HttpResponseCache.getInstalled())

        ServerSocket(0).use { server ->
            server.soTimeout = 8_000
            val secondRequestHeaders = AtomicReference("")
            val serverFailure = AtomicReference<Throwable?>(null)
            val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
            val png = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
            bitmap.recycle()
            val serverThread = thread {
                try {
                    repeat(2) { requestIndex ->
                        server.accept().use { socket ->
                        val reader = BufferedReader(InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII))
                        reader.readLine()
                        val requestHeaders = mutableListOf<String>()
                        while (true) {
                            val line = reader.readLine() ?: break
                            if (line.isEmpty()) break
                            requestHeaders += line
                        }
                        val headers = requestHeaders.joinToString("\n")
                        if (requestIndex == 1) secondRequestHeaders.set(headers)
                        val response = socket.getOutputStream()
                        if (requestIndex == 0) {
                            response.write(
                                ("HTTP/1.1 200 OK\r\nContent-Length: ${png.size}\r\nContent-Type: image/png\r\n" +
                                    "Cache-Control: max-age=0\r\nETag: \"tile-v1\"\r\nConnection: close\r\n\r\n")
                                    .toByteArray(StandardCharsets.US_ASCII)
                            )
                            response.write(png)
                        } else {
                            response.write(
                                ("HTTP/1.1 304 Not Modified\r\nCache-Control: max-age=0\r\n" +
                                    "ETag: \"tile-v1\"\r\nConnection: close\r\n\r\n")
                                    .toByteArray(StandardCharsets.US_ASCII)
                            )
                        }
                        response.flush()
                        }
                    }
                } catch (failure: Throwable) {
                    serverFailure.set(failure)
                }
            }

            val tileSource = XYTileSource(
                "Local OSM test", 0, 19, 256, ".png",
                arrayOf("http://127.0.0.1:${server.localPort}/"),
                "Test tiles",
                TileSourcePolicy(2, TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL)
            )
            val downloader = TileDownloader()
            val tileIndex = MapTileIndex.getTileIndex(1, 0, 0)

            assertNotNull(downloader.downloadTile(tileIndex, null, tileSource))
            assertNotNull(downloader.downloadTile(tileIndex, null, tileSource))
            serverThread.join(8_000)
            assertTrue("El servidor de tiles no terminó", !serverThread.isAlive)
            serverFailure.get()?.let { throw AssertionError("Falló el servidor de tiles", it) }
            assertTrue("El servidor debe recibir If-None-Match", secondRequestHeaders.get().contains("If-None-Match"))
        }
    }
}
