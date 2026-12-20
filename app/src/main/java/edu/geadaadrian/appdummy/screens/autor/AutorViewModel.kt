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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AutorViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: LibrosRepository
): ViewModel() {
    private val autorId: String = savedStateHandle.toRoute<Autor>().autorId
    private val _error = MutableStateFlow<String?>(null)


    //Si quiero mostrar una pantalla de error necesito usar combine.
    //Combine combina varios flujos en uno. En este caso combina el flujo de autor y el flujo de error.
    //Detecta cambios de ambos flujos y emite un nuevo valor cada vez que uno de ellos cambia.
    //Si no uso combine y hay un error, _error cambia, pero uiState no se actualiza y no se muestra la pantalla de error.
    val uiState: StateFlow<AutorUiState> =
        combine(repository.observarAutor(autorId), _error) { autor, error ->
            when {
                autor != null -> AutorUiState.Exito(autor)                  // hay ficha en Room: siempre se muestra
                error != null -> AutorUiState.Error(error)       // sin ficha y la red ha fallado
                else -> AutorUiState.Cargando                               // sin ficha y descargando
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
            repository.obtenerOBuscarAutor(autorId)

                .onFailure { error -> //on failure lleva dentro el error que ha ocurrido (throwable)
                    _error.value = error.message ?: "Error desconocido"

                }
                    //No pongo onSuccess porque no necesito hacer nada, ya que el repositorio guarda el autor en Room y el flujo de uiState se actualiza automáticamente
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