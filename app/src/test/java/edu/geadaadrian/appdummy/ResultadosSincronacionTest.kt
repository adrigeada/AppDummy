package edu.geadaadrian.appdummy

import edu.geadaadrian.appdummy.data.datasource.local.LocalDataSource
import edu.geadaadrian.appdummy.data.repository.LibrosRepository
import edu.geadaadrian.appdummy.data.repository.ResultadoSincronizacion
import edu.geadaadrian.appdummy.screens.listado.LibrosViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ResultadosSincronacionTest {

    private lateinit var viewModel: LibrosViewModel


    @Test
    fun `mensaje ha fallado`() {
        val resultado = ResultadoSincronizacion(
            actualizados = 0,
            sinCambios = 0,
            error = null
        )

        viewModel.mensajeDe(resultado).let { mensaje ->
            assertEquals("No se ha podido sincronizar.", mensaje)
        }

    }
}