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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.File

class DetalleViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
    private val repository: LibrosRepository,
) : AndroidViewModel(application) {

    private val libroId: String = savedStateHandle.toRoute<Detalle>().id
    val uiState = repository.observarPorId(libroId)
     .map { libro -> if (libro == null) DetalleUiState.NoEncontrado else
        DetalleUiState.Exito(libro) }
     .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000),
    DetalleUiState.Cargando)


    fun asignarPortadaLocal(uri: Uri) {
        viewModelScope.launch {
            val contexto = getApplication<Application>()
            val fichero = AlmacenPortadas.copiarDesdeUri(contexto, uri, libroId)
            repository.guardarPortadaLocal(libroId, fichero?.absolutePath)
            AlmacenPortadas.limpiarAnteriores(contexto, libroId, conservar = fichero)

        }
    }

    /**
     * Origen: cámara. CameraX ya ha escrito el JPEG en su destino definitivo,
     * así que copiarlo sería duplicar trabajo: basta con registrar su ruta.
     */
    fun asignarPortadaCapturada(uri: Uri) {
        viewModelScope.launch {
            val contexto = getApplication<Application>()
            // Uri.fromFile() conserva la ruta absoluta en uri.path.
            val fichero = uri.path?.let { File(it) }

            if (fichero != null && fichero.exists() && fichero.length() > 0) {
                repository.guardarPortadaLocal(libroId, fichero.absolutePath)
                AlmacenPortadas.limpiarAnteriores(contexto, libroId, conservar = fichero)
            }

        }
    }

    /** Elimina la portada propia y vuelve a mostrar la de Open Library. */
    fun quitarPortadaLocal() {
        viewModelScope.launch {
            val contexto = getApplication<Application>()
            repository.guardarPortadaLocal(libroId, null)
            AlmacenPortadas.limpiarAnteriores(contexto, libroId, conservar = null)

        }
    }

    companion object {
        fun factoryConId(id : String): ViewModelProvider.Factory = viewModelFactory {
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