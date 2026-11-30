package com.example.proyecto_final_eventia.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.proyecto_final_eventia.data.local.entity.EventCacheEntity
import kotlinx.coroutines.flow.Flow

// Consultas Room para guardar y leer el catálogo usado como caché sin conexión.
@Dao
interface EventCacheDao {
    // Observa la caché ordenada; Room emite otra lista cuando cambian sus filas.
    @Query("SELECT * FROM event_cache ORDER BY startsAt ASC")
    fun getAll(): Flow<List<EventCacheEntity>>

    @Query("SELECT * FROM event_cache ORDER BY startsAt ASC")
    suspend fun getAllOnce(): List<EventCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<EventCacheEntity>)

    @Query("DELETE FROM event_cache")
    suspend fun clearAll()

    // Borra e inserta en una transacción para no dejar la caché a medio reemplazar.
    @Transaction
    suspend fun replaceAll(events: List<EventCacheEntity>) {
        clearAll()
        insertAll(events)
    }

    @Query("SELECT MAX(cachedAt) FROM event_cache")
    suspend fun getLastCacheTime(): Long?
}
