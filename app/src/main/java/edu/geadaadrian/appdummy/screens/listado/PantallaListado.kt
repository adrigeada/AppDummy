package edu.geadaadrian.appdummy.screens.listado

import android.text.format.DateUtils
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.geadaadrian.appdummy.ui.theme.AppDummyTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import edu.geadaadrian.appdummy.screens.componentes.ItemLibro
import edu.geadaadrian.appdummy.screens.eventosEstados.LibrosEvento
import edu.geadaadrian.appdummy.screens.eventosEstados.LibrosUiState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.lazy.LazyColumn

// ─── screens/PantallaListado.kt ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListado(
    modifier: Modifier = Modifier,
    viewModel: LibrosViewModel = viewModel(factory = LibrosViewModel.Factory),
    onNavegaADetalle: (String) -> Unit = {},
    onNavegaAPermisos: () -> Unit = {},
    onNavegaNuevoLibro: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    val autorSeleccionado by viewModel.autorSeleccionado.collectAsStateWithLifecycle()
    val autores by viewModel.autores.collectAsStateWithLifecycle()
    val estaSincronizando by viewModel.estaSincronizando.collectAsStateWithLifecycle()
    val hayConexion by viewModel.hayConexion.collectAsStateWithLifecycle()
    val ultimaSincronizacion by viewModel.ultimaSincronizacion.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var snackbarJob by remember { mutableStateOf<Job?>(null) }

    // LaunchedEffect con Unit: se lanza una única vez al montar el Composable
    LaunchedEffect(Unit) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                is LibrosEvento.MostrarSnackbar -> {
                    // Cancelar snackbar previo si existe
                    snackbarJob?.cancel()
                    // Descarta el Snackbar visible en pantalla
                    snackbarHostState.currentSnackbarData?.dismiss()
                    // Lanzar un nuevo Snackbar
                    snackbarJob = scope.launch {
                        snackbarHostState.showSnackbar(evento.mensaje)
                    }
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AppDummy")
                        Text(
                            text = textoUltimaSincronizacion(ultimaSincronizacion),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },

                    actions = {
                        IconButton(
                            onClick = {viewModel.sincronizar()},
                            enabled = !estaSincronizando
                        ){
                            Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
                        }
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Perfil")
                        }
                        IconButton(onClick = {onNavegaAPermisos() }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Permisos")
                        }
                    }

            )
        },
        snackbarHost = {SnackbarHost(snackbarHostState)},

        floatingActionButton = {
            if (snackbarHostState.currentSnackbarData == null)
                AnimatedVisibility(snackbarHostState.currentSnackbarData == null) {
                    FloatingActionButton(onClick = onNavegaNuevoLibro) {
                        Icon(Icons.Default.Add, contentDescription = "Añadir libro")
                    }
                }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {

            // ─── Aviso de falta de conexión ─────────────────────────────────
            AnimatedVisibility(visible = !hayConexion) { BannerSinConexion() }

            // Barra de búsqueda(filtrado con Room)
            OutlinedTextField(
                value = busqueda,
                onValueChange = { viewModel.actualizarBusqueda(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Buscar libros...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    AnimatedVisibility(visible = busqueda.isNotEmpty()) {
                        IconButton(onClick = { viewModel.actualizarBusqueda("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                        }
                    }
                },
                singleLine = true
            )

            // Chips de autores
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(autores) { autor ->
                    FilterChip(
                        selected = autor == autorSeleccionado,//booleano que indica si el chip está seleccionado o no
                        onClick = { viewModel.actualizarAutorSeleccionado(autor) },
                        label = { Text(autor) }
                    )
                }
            }

            // ─── Contenido con pull-to-refresh ──────────────────────────────
            PullToRefreshBox(
                isRefreshing = estaSincronizando,
                onRefresh = { viewModel.sincronizar(forzar = true) },
                modifier = Modifier.weight(1f)
            ) {
                // when exhaustivo sobre la sealed class
                when (val estado = uiState) {
                    is LibrosUiState.Cargando ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }

                    is LibrosUiState.Error ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(estado.mensaje)
                        }

                    is LibrosUiState.Exito -> {
                        // IMPORTANTE: el contenido de PullToRefreshBox debe ser
                        // desplazable para que el gesto se detecte. Por eso el
                        // estado vacío también va dentro del LazyColumn.

                        // Filtrado de libros según la búsqueda y el autor seleccionado en UI,
                        // aunque la búsqueda ya se resuelve en SQL, el filtrado por autor
                        // se hace aquí en la UI. Esto permite que el filtrado por autor sea
                        // reactivo y no requiera una nueva consulta a la base de datos.
                        val librosFiltrados = estado.libros.filter {
                            val coincideBusqueda =
                                busqueda.isBlank() || it.titulo.contains(
                                    busqueda,
                                    ignoreCase = true
                                )
                            val coincideAutor =
                                autorSeleccionado == "Todos" || it.autor == autorSeleccionado
                            coincideBusqueda && coincideAutor
                        }
                        if (librosFiltrados.isEmpty()) {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) {
                                item {
                                    EstadoVacio(
                                        busqueda = busqueda,
                                        onAnyadir = onNavegaNuevoLibro
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(librosFiltrados, key = { it.id }) { libro ->
                                    ItemLibro(
                                        libro = libro,
                                        onClickItem = { onNavegaADetalle(libro.id) },
                                        onToggleFavorito = { viewModel.toggleFavorito(libro) },
                                        onToggleLeido = { viewModel.toggleLeido(libro) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

        }
    }
}

// Texto legible de la última sincronización. DateUtils.getRelativeTimeSpanString
// devuelve cadenas como "hace 3 horas", ya traducidas por el sistema al idioma
// del dispositivo, sin necesidad de formateadores ni de la API de java.time.
private fun textoUltimaSincronizacion(instante: Long?): String =
    if (instante == null || instante == 0L) "Sin sincronizar"
    else "Actualizado ${DateUtils.getRelativeTimeSpanString(instante)}"



@Preview(showBackground = true)
@Composable
fun PantallaListadoPreview() {
    AppDummyTheme {
        PantallaListado()
    }
}