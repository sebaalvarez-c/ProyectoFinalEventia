package com.example.proyecto_final_eventia.util

// Rechaza coordenadas nulas, infinitas o fuera de los límites geográficos.
fun hasValidCoordinates(latitude: Double?, longitude: Double?): Boolean =
    latitude != null && longitude != null &&
        latitude.isFinite() && longitude.isFinite() &&
        latitude in -90.0..90.0 && longitude in -180.0..180.0
