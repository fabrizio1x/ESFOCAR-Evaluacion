package com.duoc.esfocar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EvaluacionDao {

    @Insert
    suspend fun insertar(evaluacion: EvaluacionEntity): Long

    @Query("SELECT * FROM evaluaciones ORDER BY fecha DESC")
    fun obtenerTodas(): Flow<List<EvaluacionEntity>>

    @Query("SELECT * FROM evaluaciones WHERE aspirante = :aspirante COLLATE NOCASE ORDER BY fecha DESC")
    fun obtenerPorAspirante(aspirante: String): Flow<List<EvaluacionEntity>>

    @Update
    suspend fun actualizar(evaluacion: EvaluacionEntity)

    @Query("DELETE FROM evaluaciones WHERE id = :id")
    suspend fun eliminarPorId(id: Long)

    @Query("SELECT * FROM evaluaciones WHERE remoteId IS NULL ORDER BY fecha ASC")
    suspend fun obtenerPendientes(): List<EvaluacionEntity>

    @Query("SELECT remoteId FROM evaluaciones WHERE remoteId IS NOT NULL")
    suspend fun obtenerIdsRemotos(): List<Long>
}
