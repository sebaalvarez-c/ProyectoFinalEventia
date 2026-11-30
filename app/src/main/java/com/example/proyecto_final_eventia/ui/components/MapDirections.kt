package com.example.proyecto_final_eventia.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.proyecto_final_eventia.util.hasValidCoordinates
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

// Construye una URI geo válida para que Android la abra en una app de mapas.
internal fun buildDirectionsUri(latitude: Double, longitude: Double, label: String): String? {
    // geo: permite que el dispositivo elija su aplicación de mapas predeterminada.
    if (!hasValidCoordinates(latitude, longitude)) return null
    val coordinates = "$latitude,$longitude"
    val encodedLabel = URLEncoder.encode(label, StandardCharsets.UTF_8.name()).replace("+", "%20")
    return "geo:$coordinates?q=$coordinates($encodedLabel)"
}

// Lanza la aplicación externa de mapas; devuelve false si no se pudo abrir.
fun openMapDirections(context: Context, latitude: Double, longitude: Double, label: String): Boolean {
    val uri = buildDirectionsUri(latitude, longitude, label) ?: return false
    return try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
