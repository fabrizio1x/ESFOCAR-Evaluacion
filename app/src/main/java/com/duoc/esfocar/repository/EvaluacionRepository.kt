package com.duoc.esfocar.repository

import com.duoc.esfocar.data.EvaluacionDao
import com.duoc.esfocar.data.EvaluacionEntity
import com.duoc.esfocar.data.api.EvaluacionRemota
import com.duoc.esfocar.data.api.EvaluacionesApi
import kotlinx.coroutines.flow.Flow

/**
 * Las evaluaciones se guardan siempre primero en el teléfono (Room) y se envían
 * al microservicio cuando hay red. Así la app funciona igual sin conexión.
 */
class EvaluacionRepository(
    private val dao: EvaluacionDao,
    private val api: EvaluacionesApi? = null
) {

    val evaluaciones: Flow<List<EvaluacionEntity>> = dao.obtenerTodas()

    fun evaluacionesDe(aspirante: String): Flow<List<EvaluacionEntity>> {
        return dao.obtenerPorAspirante(aspirante.trim())
    }

    /** Crea la evaluación en el teléfono y trata de enviarla al servidor. */
    suspend fun guardar(evaluacion: EvaluacionEntity): Long {
        val id = dao.insertar(evaluacion)
        enviar(evaluacion.copy(id = id))
        return id
    }

    /**
     * Corrige la retroalimentación. Si ya estaba en el servidor, la actualiza allá también;
     * si no hay red, el cambio queda en el teléfono y se informa al usuario.
     */
    suspend fun actualizarObservaciones(evaluacion: EvaluacionEntity, observaciones: String): ResultadoOperacion {
        val actualizada = evaluacion.copy(observaciones = observaciones.trim())
        val remoteId = evaluacion.remoteId
        if (remoteId != null && api != null) {
            try {
                api.actualizar(remoteId, aRemota(actualizada))
            } catch (e: Exception) {
                return ResultadoOperacion.SIN_CONEXION
            }
        }
        dao.actualizar(actualizada)
        return ResultadoOperacion.EXITO
    }

    /** Una evaluación que ya está en el servidor solo se borra con conexión, para no dejarla huérfana. */
    suspend fun eliminar(evaluacion: EvaluacionEntity): ResultadoOperacion {
        val remoteId = evaluacion.remoteId
        if (remoteId != null && api != null) {
            try {
                api.eliminar(remoteId)
            } catch (e: Exception) {
                return ResultadoOperacion.SIN_CONEXION
            }
        }
        dao.eliminarPorId(evaluacion.id)
        return ResultadoOperacion.EXITO
    }

    /**
     * Sube lo pendiente y baja lo que otros dispositivos hayan registrado.
     * Devuelve cuántas evaluaciones cambiaron, o -1 si no se pudo hablar con el servidor.
     */
    suspend fun sincronizar(): Int {
        val servidor = api ?: return -1
        var cambios = 0
        try {
            dao.obtenerPendientes().forEach { pendiente ->
                if (enviar(pendiente)) cambios++
            }
            val conocidos = dao.obtenerIdsRemotos().toSet()
            servidor.listar()
                .filter { it.id != null && it.id !in conocidos }
                .forEach { remota ->
                    dao.insertar(desdeRemota(remota))
                    cambios++
                }
        } catch (e: Exception) {
            return -1
        }
        return cambios
    }

    private suspend fun enviar(evaluacion: EvaluacionEntity): Boolean {
        val servidor = api ?: return false
        return try {
            val creada = servidor.crear(aRemota(evaluacion))
            dao.actualizar(evaluacion.copy(remoteId = creada.id))
            true
        } catch (e: Exception) {
            false
        }
    }

    companion object {
        fun aRemota(e: EvaluacionEntity) = EvaluacionRemota(
            id = e.remoteId,
            aspirante = e.aspirante,
            rubricaId = e.rubricaId,
            rubricaTitulo = e.rubricaTitulo,
            nota = e.nota,
            observaciones = e.observaciones,
            fecha = e.fecha
        )

        fun desdeRemota(r: EvaluacionRemota) = EvaluacionEntity(
            aspirante = r.aspirante,
            rubricaId = r.rubricaId,
            rubricaTitulo = r.rubricaTitulo,
            nota = r.nota,
            observaciones = r.observaciones,
            fecha = r.fecha,
            remoteId = r.id
        )
    }
}

enum class ResultadoOperacion { EXITO, SIN_CONEXION }
