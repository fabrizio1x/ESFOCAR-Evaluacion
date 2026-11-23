package com.duoc.esfocar

import com.duoc.esfocar.data.api.Comunicado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComunicadoTest {

    @Test
    fun crearComunicadoConDatosValidos() {
        val comunicado = Comunicado(
            id = 1,
            userId = 10,
            title = "Instrucción General de Terreno",
            body = "Se recuerda portar equipo reglamentario completo."
        )

        assertEquals(1, comunicado.id)
        assertEquals(10, comunicado.userId)
        assertEquals("Instrucción General de Terreno", comunicado.title)
        assertTrue(comunicado.body.isNotEmpty())
    }

    @Test
    fun detectarComunicadoConContenidoVacio() {
        val comunicado = Comunicado(
            id = 2,
            userId = 1,
            title = "",
            body = ""
        )

        assertTrue(comunicado.title.isBlank())
        assertTrue(comunicado.body.isBlank())
    }

    @Test
    fun verificarFiltradoDeListaDeComunicados() {
        val lista = listOf(
            Comunicado(1, 1, "Aviso 1", "Cuerpo 1"),
            Comunicado(2, 2, "Aviso 2", "Cuerpo 2"),
            Comunicado(3, 1, "Aviso 3", "Cuerpo 3")
        )

        val delUsuarioUno = lista.filter { it.userId == 1 }

        assertEquals(2, delUsuarioUno.size)
        assertEquals(listOf(1, 3), delUsuarioUno.map { it.id })
    }

    @Test
    fun verificarIdentificadorPositivo() {
        val comunicado = Comunicado(5, 1, "Titulo", "Cuerpo")
        assertTrue(comunicado.id > 0)
    }
}
