package com.example.proyecto_final_eventia.ui.eventdetail

import com.example.proyecto_final_eventia.domain.model.Event

internal fun eventDescriptionForDisplay(event: Event): String? =
    event.description?.takeIf(String::isNotBlank) ?: event.summary.takeIf(String::isNotBlank)

// Los cupos no forman parte de la copia local de favoritos, así que no se inventan sin conexión.
internal fun eventCapacityLabel(event: Event, isOffline: Boolean): String =
    if (isOffline) "Cupos no disponibles sin conexión"
    else "${event.availableSpots} lugares disponibles de ${event.capacity}"
