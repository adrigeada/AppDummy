package edu.geadaadrian.appdummy.screens.autor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import edu.geadaadrian.appdummy.AppDummyApplication
import edu.geadaadrian.appdummy.data.repository.LibrosRepository
import edu.geadaadrian.appdummy.navegacion.Autor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AutorViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: LibrosRepository
): ViewModel() {
    private val autorId: String? = savedStateHandle.toRoute<Autor>().autorId

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val uiState: StateFlow<AutorUiState> = repository.observarAutor(autorId)
        .map { autor ->
            if(autor == null){//Mientras se está buscando el autor, se muestra el estado de carga
                AutorUiState.Cargando
            } else {
                AutorUiState.Exito(autor)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AutorUiState.Cargando
        )
    init {
        cargarAutor()
    }

    fun cargarAutor() {

        viewModelScope.launch {
            repository.obtenerAutor(autorId)
                .onFailure { error -> //on failure lleva dentro el error que ha ocurrido (throwable)
                    _error.value = error.message
                }
                    //No pongo onSuccess porque no necesito hacer nada, ya que el flujo de la base de datos se encargará de actualizar la UI

        }
    }

    companion object{
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as AppDummyApplication
                AutorViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = app.container.librosRepository
                )
            }
        }
    }
}