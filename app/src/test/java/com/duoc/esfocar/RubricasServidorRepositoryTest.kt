package com.duoc.esfocar

import com.duoc.esfocar.data.api.CriterioRemoto
import com.duoc.esfocar.data.api.RubricaRemota
import com.duoc.esfocar.data.api.RubricasApi
import com.duoc.esfocar.repository.RubricasServidorRepository
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RubricasServidorRepositoryTest {

    private val rubricaDeEjemplo = RubricaRemota(
        id = 4,
        codigo = "RUB-IF-02",
        nombre = "Técnicas de Defensa Personal",
        materia = "Instrucción Física",
        descripcion = "Valora la ejecución de técnicas de defensa.",
        version = "2025.1",
        criterios = listOf(
            CriterioRemoto(11, "Control de agarres", 0.30, 2),
            CriterioRemoto(10, "Postura de guardia", 0.70, 1)
        )
    )

    private class ApiFalsa(private val rubricas: List<RubricaRemota>, private val falla: Boolean = false) : RubricasApi {
        override suspend fun listar(): List<RubricaRemota> {
            if (falla) throw IOException("sin red")
            return rubricas
        }

        override suspend fun obtener(id: Long): RubricaRemota = rubricas.first { it.id == id }
    }

    @Test
    fun convierteLasRubricasDelServidorAlModeloDeLaPantalla() = runBlocking {
        val resultado = RubricasServidorRepository(ApiFalsa(listOf(rubricaDeEjemplo))).obtener()
        assertNotNull(resultado)
        val item = resultado!!.single()
        assertEquals("rub-4", item.id)
        assertEquals("Técnicas de Defensa Personal", item.titulo)
        assertEquals("Instrucción Física", item.categoria)
        assertEquals(RubricasServidorRepository.MINUTOS_POR_DEFECTO, item.tiempoEstimadoMinutos)
    }

    @Test
    fun ordenaLosCriteriosYConvierteLaPonderacionAPorcentaje() = runBlocking {
        val item = RubricasServidorRepository.aItem(rubricaDeEjemplo)
        assertEquals(listOf("Postura de guardia", "Control de agarres"), item.criterios.map { it.nombre })
        assertEquals(listOf(70, 30), item.criterios.map { it.ponderacion })
        assertEquals(100, item.criterios.sumOf { it.ponderacion })
    }

    @Test
    fun siElServidorNoRespondeDevuelveNulo() = runBlocking {
        assertNull(RubricasServidorRepository(ApiFalsa(emptyList(), falla = true)).obtener())
    }

    @Test
    fun rubricaSinDescripcionNiIdUsaValoresPorDefecto() {
        val item = RubricasServidorRepository.aItem(
            RubricaRemota(codigo = "RUB-X", nombre = "Sin datos", materia = "Otra", descripcion = null, version = null)
        )
        assertEquals("rub-RUB-X", item.id)
        assertEquals("", item.descripcion)
        assertEquals(0, item.criterios.size)
    }
}
