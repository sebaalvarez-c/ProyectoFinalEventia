package com.example.proyecto_final_eventia.domain.repository

import com.example.proyecto_final_eventia.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val token: Flow<String?>
    val currentUser: Flow<User?>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(name: String, email: String, password: String): Result<User>
    suspend fun logout()
    suspend fun getMe(): Result<User>
}
