package edu.geadaadrian.appdummy.screens.autor

import edu.geadaadrian.appdummy.data.model.Autor

sealed class AutorUiState {
    data object Cargando : AutorUiState()
    data class Exito(val autor: Autor) : AutorUiState()
    data class Error(val mensaje: String) : AutorUiState()
}