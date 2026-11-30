package com.example.proyecto_final_eventia.ui.map

import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.util.hasValidCoordinates

// Solo eventos con ubicación válida pueden convertirse en marcadores del mapa.
// Descarta eventos sin coordenadas válidas y aplica la categoría seleccionada.
internal fun filterMappableEvents(events: List<Event>, categoryId: Int? = null): List<Event> =
    events.filter { event ->
        hasValidCoordinates(event.venue.lat, event.venue.lng) &&
            (categoryId == null || event.category.id == categoryId)
    }

// Calcula kilómetros entre coordenadas con la fórmula de Haversine.
internal fun distanceBetweenKm(
    fromLatitude: Double,
    fromLongitude: Double,
    toLatitude: Double,
    toLongitude: Double
): Double {
    // Haversine aproxima la distancia real entre dos coordenadas sobre la Tierra.
    val earthRadiusKm = 6371.0
    val latitudeDelta = Math.toRadians(toLatitude - fromLatitude)
    val longitudeDelta = Math.toRadians(toLongitude - fromLongitude)
    val fromLatitudeRadians = Math.toRadians(fromLatitude)
    val toLatitudeRadians = Math.toRadians(toLatitude)
    val a = kotlin.math.sin(latitudeDelta / 2).let { it * it } +
        kotlin.math.cos(fromLatitudeRadians) * kotlin.math.cos(toLatitudeRadians) *
        kotlin.math.sin(longitudeDelta / 2).let { it * it }
    return 2 * earthRadiusKm * kotlin.math.asin(kotlin.math.sqrt(a.coerceIn(0.0, 1.0)))
}
