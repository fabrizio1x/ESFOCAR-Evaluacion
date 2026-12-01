package com.duoc.esfocar

import com.duoc.esfocar.data.EvaluacionEntity
import com.duoc.esfocar.repository.EvaluacionRepository
import com.duoc.esfocar.ui.rubricas.RubricaItem
import com.duoc.esfocar.viewmodel.GestorEvaluaciones
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GestorEvaluacionesTest {

    private val dao = EvaluacionDaoEnMemoria()
    private val api = EvaluacionesApiFalsa()
    private val red = MutableStateFlow(false)
    private val gestor = GestorEvaluaciones(
        scope = CoroutineScope(Dispatchers.Unconfined),
        repository = EvaluacionRepository(dao, api),
        hayConexion = red
    )

    private val rubrica = RubricaItem(
        id = "rub-1",
        titulo = "Control vehicular",
        descripcion = "Descripción",
        categoria = "Tránsito",
        tiempoEstimadoMinutos = 20
    )

    private fun guardar(aspirante: String = "Ana Rojas") {
        gestor.guardarEvaluacion(aspirante, rubrica, 5.5, "Muy buen desempeño en terreno", null) {}
    }

    @Test
    fun guardarCreaLaEvaluacionYAvisaCuandoTermina() {
        var avisada = false
        gestor.guardarEvaluacion("  Ana Rojas ", rubrica, 6.0, " Excelente trabajo en la inspección ", "foto.jpg") {
            avisada = true
        }
        assertTrue(avisada)
        val guardada = dao.todas.single()
        assertEquals("Ana Rojas", guardada.aspirante)
        assertEquals("Excelente trabajo en la inspección", guardada.observaciones)
        assertEquals("foto.jpg", guardada.fotoRuta)
    }

    @Test
    fun alVolverLaRedSubeLasPendientes() {
        api.sinRed = true
        guardar()
        assertFalse(dao.todas.single().sincronizada)
        api.sinRed = false
        red.value = true
        assertTrue(dao.todas.single().sincronizada)
        assertNull(gestor.mensaje)
        assertFalse(gestor.sincronizando)
    }

    @Test
    fun sincronizarManualAvisaCuandoTodoEstaAlDia() {
        gestor.sincronizar()
        assertEquals("Todo está sincronizado.", gestor.mensaje)
    }

    @Test
    fun sincronizarManualAvisaCuantasCambiaron() {
        api.sinRed = true
        guardar()
        api.sinRed = false
        gestor.sincronizar()
        assertEquals("Sincronización lista: 1 evaluación(es) actualizada(s).", gestor.mensaje)
    }

    @Test
    fun sincronizarSinServidorAvisaQueSeReintentara() {
        api.sinRed = true
        gestor.sincronizar()
        assertEquals("No se pudo conectar con el servidor. Se reintentará al volver la red.", gestor.mensaje)
    }

    @Test
    fun sincronizarSinAvisoNoDejaMensaje() {
        gestor.sincronizar(avisar = false)
        assertNull(gestor.mensaje)
    }

    @Test
    fun editarConTextoCortoMuestraElErrorDeValidacion() {
        guardar()
        gestor.editarObservaciones(dao.todas.single(), "corto")
        assertEquals("Escribe una observación de al menos 15 letras", gestor.mensaje)
        assertEquals("Muy buen desempeño en terreno", dao.todas.single().observaciones)
    }

    @Test
    fun editarConTextoValidoActualizaYAvisa() {
        guardar()
        gestor.editarObservaciones(dao.todas.single(), "Retroalimentación corregida por el instructor")
        assertEquals("Retroalimentación actualizada.", gestor.mensaje)
        assertEquals("Retroalimentación corregida por el instructor", dao.todas.single().observaciones)
    }

    @Test
    fun editarSinRedAvisaQueNoSePudo() {
        guardar()
        api.sinRed = true
        gestor.editarObservaciones(dao.todas.single(), "Retroalimentación corregida por el instructor")
        assertEquals("Sin conexión: no se pudo actualizar en el servidor.", gestor.mensaje)
    }

    @Test
    fun eliminarBorraYAvisa() {
        guardar()
        gestor.eliminar(dao.todas.single())
        assertEquals("Evaluación eliminada.", gestor.mensaje)
        assertTrue(dao.todas.isEmpty())
    }

    @Test
    fun eliminarSincronizadaSinRedAvisaYConserva() {
        guardar()
        api.sinRed = true
        gestor.eliminar(dao.todas.single())
        assertEquals("Necesitas conexión para eliminar una evaluación ya sincronizada.", gestor.mensaje)
        assertEquals(1, dao.todas.size)
    }

    @Test
    fun mensajeMostradoLimpiaElMensaje() {
        gestor.sincronizar()
        gestor.mensajeMostrado()
        assertNull(gestor.mensaje)
    }

    @Test
    fun evaluacionesDeYEvaluacionesExponenLosDatos() = runBlocking {
        guardar("Ana Rojas")
        guardar("Luis Soto")
        assertEquals(2, gestor.evaluaciones.first().size)
        val deAna: List<EvaluacionEntity> = gestor.evaluacionesDe("ana rojas").first()
        assertEquals(1, deAna.size)
    }
}
