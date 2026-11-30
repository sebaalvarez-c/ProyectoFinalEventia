package com.example.proyecto_final_eventia.domain.model

// Versión breve de Venue incluida dentro de un evento.
data class VenueSummary(
    val id: Int,
    val name: String,
    val address: String,
    val lat: Double?,
    val lng: Double?
)
