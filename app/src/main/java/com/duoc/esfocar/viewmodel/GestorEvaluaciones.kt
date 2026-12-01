package com.duoc.esfocar.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.duoc.esfocar.data.EvaluacionEntity
import com.duoc.esfocar.repository.EvaluacionRepository
import com.duoc.esfocar.repository.ResultadoOperacion
import com.duoc.esfocar.ui.rubricas.RubricaItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Lógica de las evaluaciones (guardar, sincronizar, editar y eliminar).
 * Está separada del ViewModel de Android para poder probarla sin teléfono.
 */
class GestorEvaluaciones(
    private val scope: CoroutineScope,
    private val repository: EvaluacionRepository,
    hayConexion: Flow<Boolean>
) {

    val evaluaciones: Flow<List<EvaluacionEntity>> = repository.evaluaciones

    /** Mensaje para mostrar al usuario después de sincronizar, editar o borrar. */
    var mensaje by mutableStateOf<String?>(null)
        private set

    var sincronizando by mutableStateOf(false)
        private set

    init {
        // Cada vez que vuelve la red se suben las evaluaciones pendientes.
        scope.launch {
            hayConexion.collect { conectado ->
                if (conectado) sincronizarAhora(avisar = false)
            }
        }
    }

    fun evaluacionesDe(aspirante: String): Flow<List<EvaluacionEntity>> {
        return repository.evaluacionesDe(aspirante)
    }

    fun guardarEvaluacion(
        aspirante: String,
        rubrica: RubricaItem,
        nota: Double,
        observaciones: String,
        fotoRuta: String?,
        onGuardada: () -> Unit
    ) {
        scope.launch {
            repository.guardar(
                EvaluacionEntity(
                    aspirante = aspirante.trim(),
                    rubricaId = rubrica.id,
                    rubricaTitulo = rubrica.titulo,
                    nota = nota,
                    observaciones = observaciones.trim(),
                    fotoRuta = fotoRuta
                )
            )
            onGuardada()
        }
    }

    fun sincronizar(avisar: Boolean = true) {
        scope.launch { sincronizarAhora(avisar) }
    }

    private suspend fun sincronizarAhora(avisar: Boolean) {
        sincronizando = true
        val cambios = repository.sincronizar()
        sincronizando = false
        if (avisar) {
            mensaje = when {
                cambios < 0 -> "No se pudo conectar con el servidor. Se reintentará al volver la red."
                cambios == 0 -> "Todo está sincronizado."
                else -> "Sincronización lista: $cambios evaluación(es) actualizada(s)."
            }
        }
    }

    fun editarObservaciones(evaluacion: EvaluacionEntity, observaciones: String) {
        val error = ValidadorEvaluacion.validarRetroalimentacion(observaciones)
        if (error != null) {
            mensaje = error
            return
        }
        scope.launch {
            mensaje = when (repository.actualizarObservaciones(evaluacion, observaciones)) {
                ResultadoOperacion.EXITO -> "Retroalimentación actualizada."
                ResultadoOperacion.SIN_CONEXION -> "Sin conexión: no se pudo actualizar en el servidor."
            }
        }
    }

    fun eliminar(evaluacion: EvaluacionEntity) {
        scope.launch {
            mensaje = when (repository.eliminar(evaluacion)) {
                ResultadoOperacion.EXITO -> "Evaluación eliminada."
                ResultadoOperacion.SIN_CONEXION -> "Necesitas conexión para eliminar una evaluación ya sincronizada."
            }
        }
    }

    fun mensajeMostrado() {
        mensaje = null
    }
}
