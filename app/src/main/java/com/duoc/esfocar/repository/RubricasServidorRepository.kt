package com.duoc.esfocar.repository

import com.duoc.esfocar.data.api.RubricaRemota
import com.duoc.esfocar.data.api.RubricasApi
import com.duoc.esfocar.ui.rubricas.CriterioItem
import com.duoc.esfocar.ui.rubricas.RubricaItem
import kotlin.math.roundToInt

/** Lee las rúbricas oficiales desde el microservicio ms-rubricas. */
class RubricasServidorRepository(private val api: RubricasApi) {

    /** Devuelve las rúbricas del servidor, o null si no hay conexión con él. */
    suspend fun obtener(): List<RubricaItem>? {
        return try {
            api.listar().map(::aItem)
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        const val MINUTOS_POR_DEFECTO = 20

        fun aItem(r: RubricaRemota) = RubricaItem(
            id = "rub-${r.id ?: r.codigo}",
            titulo = r.nombre,
            descripcion = r.descripcion.orEmpty(),
            categoria = r.materia,
            tiempoEstimadoMinutos = MINUTOS_POR_DEFECTO,
            criterios = r.criterios.sortedBy { it.orden }.map { c ->
                CriterioItem(
                    id = "crit-${c.id ?: c.orden}",
                    nombre = c.descripcion,
                    descripcion = "Ponderación ${(c.ponderacion * 100).roundToInt()}%",
                    ponderacion = (c.ponderacion * 100).roundToInt()
                )
            }
        )
    }
}
