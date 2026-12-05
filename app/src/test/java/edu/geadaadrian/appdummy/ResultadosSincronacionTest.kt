package edu.geadaadrian.appdummy

import edu.geadaadrian.appdummy.data.datasource.local.LocalDataSource
import edu.geadaadrian.appdummy.data.repository.LibrosRepository
import edu.geadaadrian.appdummy.data.repository.ResultadoSincronizacion
import edu.geadaadrian.appdummy.screens.listado.LibrosViewModel
import edu.geadaadrian.appdummy.utils.ObservadorConectividad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test


class ResultadosSincronacionTest {

    @Test
    fun `mensaje ha fallado`() {
        val resultado = ResultadoSincronizacion(
            actualizados = 0,
            sinCambios = 0,
            error = "Error de red"
        )
        assertTrue(resultado.haFallado)
        assertEquals("Error de red", resultado.mensaje())

    }

    @Test
    fun `mensaje sin cambios`() {
        val resultado = ResultadoSincronizacion(
            actualizados = 0,
            sinCambios = 0,
            error = null
        )
        assertEquals("La biblioteca ya está actualizada.", resultado.mensaje())
    }

    @Test
    fun `mensaje sin actualizaciones`() {
        val resultado = ResultadoSincronizacion(
            actualizados = 0,
            sinCambios = 5,
            error = null
        )

        assertEquals("Comprobados 5 libros, sin cambios.", resultado.mensaje())
    }

    @Test
    fun `mensaje con actualizaciones`() {
        val resultado = ResultadoSincronizacion(
            actualizados = 3,
            sinCambios = 2,
            error = null
        )
        assertEquals("Actualizados 3 de 5 libros.", resultado.mensaje())
    }

}