package com.duoc.esfocar

import com.duoc.esfocar.data.EvaluacionDao
import com.duoc.esfocar.data.EvaluacionEntity
import com.duoc.esfocar.data.api.EvaluacionRemota
import com.duoc.esfocar.data.api.EvaluacionesApi
import com.duoc.esfocar.repository.EvaluacionRepository
import com.duoc.esfocar.repository.ResultadoOperacion
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tabla falsa en memoria para probar el repositorio sin teléfono ni base real. */
class EvaluacionDaoEnMemoria : EvaluacionDao {
    private val filas = MutableStateFlow<List<EvaluacionEntity>>(emptyList())
    private var siguienteId = 1L

    val todas: List<EvaluacionEntity> get() = filas.value

    override suspend fun insertar(evaluacion: EvaluacionEntity): Long {
        val id = siguienteId++
        filas.value = filas.value + evaluacion.copy(id = id)
        return id
    }

    override fun obtenerTodas(): Flow<List<EvaluacionEntity>> =
        filas.map { it.sortedByDescending { e -> e.fecha } }

    override fun obtenerPorAspirante(aspirante: String): Flow<List<EvaluacionEntity>> =
        filas.map { lista -> lista.filter { it.aspirante.equals(aspirante, ignoreCase = true) } }

    override suspend fun actualizar(evaluacion: EvaluacionEntity) {
        filas.value = filas.value.map { if (it.id == evaluacion.id) evaluacion else it }
    }

    override suspend fun eliminarPorId(id: Long) {
        filas.value = filas.value.filter { it.id != id }
    }

    override suspend fun obtenerPendientes(): List<EvaluacionEntity> =
        filas.value.filter { it.remoteId == null }

    override suspend fun obtenerIdsRemotos(): List<Long> =
        filas.value.mapNotNull { it.remoteId }
}

/** Microservicio falso: guarda en una lista y puede simular que no hay red. */
class EvaluacionesApiFalsa : EvaluacionesApi {
    val almacenadas = mutableListOf<EvaluacionRemota>()
    var sinRed = false
    private var siguienteId = 100L

    private fun revisarRed() {
        if (sinRed) throw IOException("sin red")
    }

    override suspend fun listar(): List<EvaluacionRemota> {
        revisarRed()
        return almacenadas.toList()
    }

    override suspend fun crear(evaluacion: EvaluacionRemota): EvaluacionRemota {
        revisarRed()
        val creada = evaluacion.copy(id = siguienteId++)
        almacenadas.add(creada)
        return creada
    }

    override suspend fun actualizar(id: Long, evaluacion: EvaluacionRemota): EvaluacionRemota {
        revisarRed()
        val nueva = evaluacion.copy(id = id)
        almacenadas.replaceAll { if (it.id == id) nueva else it }
        return nueva
    }

    override suspend fun eliminar(id: Long) {
        revisarRed()
        almacenadas.removeAll { it.id == id }
    }
}

class EvaluacionRepositoryTest {

    private val dao = EvaluacionDaoEnMemoria()
    private val api = EvaluacionesApiFalsa()
    private val repository = EvaluacionRepository(dao, api)

    private fun evaluacion(aspirante: String = "Ana Rojas", nota: Double = 5.5, fecha: Long = 1L) =
        EvaluacionEntity(
            aspirante = aspirante,
            rubricaId = "rub-1",
            rubricaTitulo = "Control vehicular",
            nota = nota,
            observaciones = "Muy buen desempeño en terreno",
            fecha = fecha
        )

    @Test
    fun guardarConRedSubeAlServidorYMarcaComoSincronizada() = runBlocking {
        repository.guardar(evaluacion())
        assertEquals(1, api.almacenadas.size)
        assertTrue(dao.todas.single().sincronizada)
        assertEquals(api.almacenadas.single().id, dao.todas.single().remoteId)
    }

    @Test
    fun guardarSinRedDejaLaEvaluacionPendienteEnElTelefono() = runBlocking {
        api.sinRed = true
        repository.guardar(evaluacion())
        assertTrue(api.almacenadas.isEmpty())
        assertFalse(dao.todas.single().sincronizada)
    }

    @Test
    fun guardarSinServidorConfiguradoSoloGuardaLocal() = runBlocking {
        val soloLocal = EvaluacionRepository(dao)
        soloLocal.guardar(evaluacion())
        assertEquals(1, dao.todas.size)
        assertNull(dao.todas.single().remoteId)
        assertEquals(-1, soloLocal.sincronizar())
    }

    @Test
    fun sincronizarSubeLasPendientesCuandoVuelveLaRed() = runBlocking {
        api.sinRed = true
        repository.guardar(evaluacion("Ana Rojas"))
        repository.guardar(evaluacion("Luis Soto"))
        api.sinRed = false
        val cambios = repository.sincronizar()
        assertEquals(2, cambios)
        assertEquals(2, api.almacenadas.size)
        assertTrue(dao.todas.all { it.sincronizada })
    }

    @Test
    fun sincronizarBajaLasEvaluacionesQueSoloEstanEnElServidor() = runBlocking {
        api.almacenadas.add(
            EvaluacionRemota(7, "Pedro Díaz", "rub-2", "Registro", 6.0, "Excelente técnica de palpación", 5L)
        )
        val cambios = repository.sincronizar()
        assertEquals(1, cambios)
        val bajada = dao.todas.single()
        assertEquals("Pedro Díaz", bajada.aspirante)
        assertEquals(7L, bajada.remoteId)
    }

    @Test
    fun sincronizarDosVecesNoDuplica() = runBlocking {
        api.almacenadas.add(EvaluacionRemota(7, "Pedro Díaz", "rub-2", "Registro", 6.0, "Excelente técnica", 5L))
        repository.sincronizar()
        assertEquals(0, repository.sincronizar())
        assertEquals(1, dao.todas.size)
    }

    @Test
    fun sincronizarSinRedDevuelveMenosUno() = runBlocking {
        api.sinRed = true
        assertEquals(-1, repository.sincronizar())
    }

    @Test
    fun actualizarObservacionesCambiaLocalYServidor() = runBlocking {
        repository.guardar(evaluacion())
        val guardada = dao.todas.single()
        val resultado = repository.actualizarObservaciones(guardada, "  Retroalimentación corregida por el docente  ")
        assertEquals(ResultadoOperacion.EXITO, resultado)
        assertEquals("Retroalimentación corregida por el docente", dao.todas.single().observaciones)
        assertEquals("Retroalimentación corregida por el docente", api.almacenadas.single().observaciones)
    }

    @Test
    fun actualizarObservacionesSinRedNoCambiaNada() = runBlocking {
        repository.guardar(evaluacion())
        val guardada = dao.todas.single()
        api.sinRed = true
        val resultado = repository.actualizarObservaciones(guardada, "Texto nuevo que no se debe guardar")
        assertEquals(ResultadoOperacion.SIN_CONEXION, resultado)
        assertEquals("Muy buen desempeño en terreno", dao.todas.single().observaciones)
    }

    @Test
    fun actualizarUnaEvaluacionPendienteSoloCambiaLocal() = runBlocking {
        api.sinRed = true
        repository.guardar(evaluacion())
        val resultado = repository.actualizarObservaciones(dao.todas.single(), "Corrección hecha sin conexión")
        assertEquals(ResultadoOperacion.EXITO, resultado)
        assertEquals("Corrección hecha sin conexión", dao.todas.single().observaciones)
    }

    @Test
    fun eliminarBorraLocalYServidor() = runBlocking {
        repository.guardar(evaluacion())
        val resultado = repository.eliminar(dao.todas.single())
        assertEquals(ResultadoOperacion.EXITO, resultado)
        assertTrue(dao.todas.isEmpty())
        assertTrue(api.almacenadas.isEmpty())
    }

    @Test
    fun eliminarUnaSincronizadaSinRedNoLaBorra() = runBlocking {
        repository.guardar(evaluacion())
        api.sinRed = true
        val resultado = repository.eliminar(dao.todas.single())
        assertEquals(ResultadoOperacion.SIN_CONEXION, resultado)
        assertEquals(1, dao.todas.size)
    }

    @Test
    fun eliminarUnaPendienteFuncionaSinRed() = runBlocking {
        api.sinRed = true
        repository.guardar(evaluacion())
        val resultado = repository.eliminar(dao.todas.single())
        assertEquals(ResultadoOperacion.EXITO, resultado)
        assertTrue(dao.todas.isEmpty())
    }

    @Test
    fun evaluacionesDeFiltraPorAspiranteSinImportarMayusculas() = runBlocking {
        repository.guardar(evaluacion("Ana Rojas"))
        repository.guardar(evaluacion("Luis Soto"))
        val lista = repository.evaluacionesDe("  ana rojas ").first()
        assertEquals(1, lista.size)
        assertNotNull(lista.firstOrNull { it.aspirante == "Ana Rojas" })
    }

    @Test
    fun laConversionAlServidorYDeVueltaConservaLosDatos() {
        val original = evaluacion("Ana Rojas", 6.25, 99L).copy(remoteId = 3L)
        val remota = EvaluacionRepository.aRemota(original)
        assertEquals(3L, remota.id)
        assertEquals(6.25, remota.nota, 0.0)
        val devuelta = EvaluacionRepository.desdeRemota(remota)
        assertEquals(original.aspirante, devuelta.aspirante)
        assertEquals(3L, devuelta.remoteId)
        assertEquals(99L, devuelta.fecha)
    }
}
