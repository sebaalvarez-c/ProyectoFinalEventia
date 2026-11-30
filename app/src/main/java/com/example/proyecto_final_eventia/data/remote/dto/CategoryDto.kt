package com.example.proyecto_final_eventia.data.remote.dto

import com.example.proyecto_final_eventia.domain.model.Category

// Estructura de categoría recibida desde la API.
data class CategoryDto(
    val id: Int,
    val name: String
)

// Adapta la respuesta remota al modelo que usa el resto de la app.
fun CategoryDto.toDomain() = Category(id = id, name = name)
