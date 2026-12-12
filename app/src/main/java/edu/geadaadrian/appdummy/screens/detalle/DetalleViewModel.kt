package edu.geadaadrian.appdummy.screens.detalle

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import edu.geadaadrian.appdummy.AppDummyApplication
import edu.geadaadrian.appdummy.data.repository.LibrosRepository
import edu.geadaadrian.appdummy.navegacion.Detalle
import edu.geadaadrian.appdummy.utils.AlmacenPortadas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.net.Uri

class DetalleViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
    private val repository: LibrosRepository,
) : AndroidViewModel(application) {

    private val libroId: String = savedStateHandle.toRoute<Detalle>().id
    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Cargando)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()


    init {
        cargarDetalle()
    }

    private fun cargarDetalle() {
        viewModelScope.launch {
            val libro = repository.obtenerPorId(libroId)
            _uiState.value = if (libro != null) DetalleUiState.Exito(libro)
            else DetalleUiState.NoEncontrado
        }
    }

    fun asignarPortadaLocal(uri: Uri) {
        viewModelScope.launch {
            val contexto = getApplication<Application>()
            val fichero = AlmacenPortadas.copiarDesdeUri(contexto, uri, libroId)
            repository.guardarPortadaLocal(libroId, fichero?.absolutePath)
            AlmacenPortadas.limpiarAnteriores(contexto, libroId, conservar = fichero)
            cargarDetalle()
        }
    }

    /** Elimina la portada propia y vuelve a mostrar la de Open Library. */
    fun quitarPortadaLocal() {
        viewModelScope.launch {
            val contexto = getApplication<Application>()
            repository.guardarPortadaLocal(libroId, null)
            AlmacenPortadas.limpiarAnteriores(contexto, libroId, conservar = null)
            cargarDetalle()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                )as AppDummyApplication
                DetalleViewModel(
                    application = app,
                    savedStateHandle = createSavedStateHandle(),
                    repository = app.container.librosRepository
                )
            }
        }
    }
}