package com.example.proyecto_final_eventia.util

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

// Funciones para convertir fechas de la API al formato legible de la interfaz.
fun formatEventDate(isoDate: String, zoneId: ZoneId = ZoneId.systemDefault()): String {
    return try {
        // Convierte el instante del servidor a la zona local del usuario antes de mostrarlo.
        val localDateTime = OffsetDateTime.parse(isoDate).atZoneSameInstant(zoneId)
        val formatter = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", Locale.forLanguageTag("es-BO"))
        localDateTime.format(formatter)
    } catch (e: Exception) {
        isoDate
    }
}

// Convierte la fecha de caché en una etiqueta breve para el aviso offline.
fun formatCacheAge(cachedAt: Long?): String {
    if (cachedAt == null) return ""
    val diff = System.currentTimeMillis() - cachedAt
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    return when {
        hours >= 1 -> "datos de hace ${hours}h"
        minutes >= 1 -> "datos de hace ${minutes}min"
        else -> "datos recientes"
    }
}
