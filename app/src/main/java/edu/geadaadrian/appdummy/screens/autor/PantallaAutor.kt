package edu.geadaadrian.appdummy.screens.autor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.geadaadrian.appdummy.screens.componentes.CaratulaLibro
import androidx.compose.foundation.lazy.items

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAutor(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AutorViewModel = viewModel(factory = AutorViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text((uiState as? AutorUiState.Exito)?.autor?.nombre ?: "Autor" )},
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)){
            when(val estado = uiState){
                is AutorUiState.Cargando ->{
                    CircularProgressIndicator(modifier = Modifier.align(alignment = Alignment.Center))
                }
                is AutorUiState.Exito ->{
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            CaratulaLibro(
                                coverUrl = estado.autor.foto,
                                portadaLocal = null,
                                titulo = estado.autor.nombre,
                                modifier = Modifier.width(160.dp)
                            )

                            Text(
                                text = estado.autor.nombre,
                                style = MaterialTheme.typography.headlineMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                estado.autor.fechaNacimiento?.let{ nacimiento ->
                                    Text(
                                        text = "Nacimiento: $nacimiento",
                                        style = MaterialTheme.typography.bodyLarge
                                    )

                                }

                                estado.autor.fechaFallecimiento?.let{ fallecimiento ->
                                    Text(
                                        text = "Fallecimiento: $fallecimiento",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }

                        estado.autor.biografia?.let { biografia ->
                            item {
                                Text(
                                    text = "Biografía",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = biografia,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                        }
                        if (estado.autor.obras.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Obras",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            items(estado.autor.obras) { titulo ->
                                Text(
                                    text = titulo,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                is AutorUiState.Error ->{
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = estado.mensaje,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onVolver) { Text("Volver al libro") }
                    }
                }
            }
        }

    }

}