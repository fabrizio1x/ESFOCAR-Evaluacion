package com.duoc.esfocar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.data.EsfocarDatabase
import com.duoc.esfocar.data.EvaluacionEntity
import com.duoc.esfocar.data.api.MicroserviciosClient
import com.duoc.esfocar.recursos.MonitorRed
import com.duoc.esfocar.repository.EvaluacionRepository
import com.duoc.esfocar.ui.rubricas.RubricaItem
import kotlinx.coroutines.flow.Flow

/** Une la lógica de GestorEvaluaciones con el ciclo de vida de Android. */
class EvaluacionesViewModel(application: Application) : AndroidViewModel(application) {

    private val gestor = GestorEvaluaciones(
        scope = viewModelScope,
        repository = EvaluacionRepository(
            EsfocarDatabase.obtener(application).evaluacionDao(),
            MicroserviciosClient.evaluaciones
        ),
        hayConexion = MonitorRed(application).estado
    )

    val evaluaciones: Flow<List<EvaluacionEntity>> = gestor.evaluaciones

    val hayConexion: Flow<Boolean> = MonitorRed(application).estado

    val mensaje: String? get() = gestor.mensaje

    val sincronizando: Boolean get() = gestor.sincronizando

    fun evaluacionesDe(aspirante: String): Flow<List<EvaluacionEntity>> = gestor.evaluacionesDe(aspirante)

    fun guardarEvaluacion(
        aspirante: String,
        rubrica: RubricaItem,
        nota: Double,
        observaciones: String,
        fotoRuta: String?,
        onGuardada: () -> Unit
    ) = gestor.guardarEvaluacion(aspirante, rubrica, nota, observaciones, fotoRuta, onGuardada)

    fun sincronizar(avisar: Boolean = true) = gestor.sincronizar(avisar)

    fun editarObservaciones(evaluacion: EvaluacionEntity, observaciones: String) =
        gestor.editarObservaciones(evaluacion, observaciones)

    fun eliminar(evaluacion: EvaluacionEntity) = gestor.eliminar(evaluacion)

    fun mensajeMostrado() = gestor.mensajeMostrado()
}
