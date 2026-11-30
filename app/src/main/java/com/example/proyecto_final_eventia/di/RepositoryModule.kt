package com.example.proyecto_final_eventia.di

import com.example.proyecto_final_eventia.data.repository.AuthRepositoryImpl
import com.example.proyecto_final_eventia.data.repository.EventRepositoryImpl
import com.example.proyecto_final_eventia.data.repository.VenueRepositoryImpl
import com.example.proyecto_final_eventia.domain.repository.AuthRepository
import com.example.proyecto_final_eventia.domain.repository.EventRepository
import com.example.proyecto_final_eventia.domain.repository.VenueRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Le indica a Hilt qué implementación de data corresponde a cada contrato de domain.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    // Hilt entrega contratos de dominio y mantiene una implementación compartida por app.
    @Binds
    @Singleton
    abstract fun bindEventRepository(implementation: EventRepositoryImpl): EventRepository

    @Binds
    @Singleton
    abstract fun bindVenueRepository(implementation: VenueRepositoryImpl): VenueRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(implementation: AuthRepositoryImpl): AuthRepository
}
