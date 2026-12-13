package edu.geadaadrian.appdummy.navegacion

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import edu.geadaadrian.appdummy.screens.autor.PantallaAutor
import edu.geadaadrian.appdummy.screens.bienvenida.PantallaBienvenida
import edu.geadaadrian.appdummy.screens.camara.PantallaCamara
import edu.geadaadrian.appdummy.screens.detalle.PantallaDetalle
import edu.geadaadrian.appdummy.screens.favoritos.PantallaFavoritos
import edu.geadaadrian.appdummy.screens.listado.PantallaListado
import edu.geadaadrian.appdummy.screens.nuevo.PantallaNuevoLibro
import edu.geadaadrian.appdummy.screens.permisos.PantallaGestionPermisos

private const val CLAVE_PORTADA = "portadaCapturada"
@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
             AppDummyBottomBar(navController = navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Inicio,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable<Inicio> {
                PantallaBienvenida(
                    onEntrar = {
                        navController.navigate(Listado) {
                            popUpTo(Inicio) { inclusive = true }
                        }
                    }
                )
            }

            composable<Listado> {
                PantallaListado(    // <- Composable de la pantalla listado.
                    onNavegaADetalle = { id ->
                        navController.navigate(Detalle(id = id))    // <- Ruta de Navegación a la pantalla detalle con el id del libro.
                    },
                    onNavegaAPermisos = {
                        navController.navigate(Permisos)    // <- Ruta de Navegación a la pantalla de permisos.
                    },
                    onNavegaNuevoLibro = {
                        navController.navigate(NuevoLibro)    // <- Ruta de Navegación a la pantalla de nuevo libro.
                    }
                )
            }

            composable<Detalle> {
                PantallaDetalle(
                    onVolver = { navController.navigateUp() },
                    onAbrirCamara = { idLibro ->
                        navController.navigate(Camara(libroId = idLibro))
                    },
                    onAutor = { autorId ->
                        navController.navigate(Autor(autorId = autorId ?: ""))
                    }

                )
            }

            composable<Favoritos> {
                PantallaFavoritos(
                    onNavegaADetalle = { id ->
                        navController.navigate(Detalle(id = id))
                    },
                    onNavegaAPermisos = {
                        navController.navigate(Permisos)
                    }

                )
            }

            composable<Permisos> {
                PantallaGestionPermisos(
                    onVolver = { navController.navigateUp() }

                )
            }

            composable<NuevoLibro> {
                PantallaNuevoLibro(
                    onGuardado = { navController.navigateUp() },
                    onCancelar = { navController.navigateUp() }
                )
            }

            composable<Camara> {backStackEntry ->
                val ruta: Camara = backStackEntry.toRoute<Camara>()
                PantallaCamara(
                    libroId = ruta.libroId,
                    onVolver = { navController.navigateUp() },
                    onFotoCapturada = { uri ->
                        // La foto ya está escrita. Dejamos su Uri en la entrada anterior
                        // de la pila —la de Detalle— y volvemos.
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(CLAVE_PORTADA, uri)
                        navController.navigateUp()
                    }

                )
            }

            composable<Autor> { backStackEntry ->
                val ruta: Autor = backStackEntry.toRoute<Autor>()
                PantallaAutor()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppNavigationPreview(){
    AppNavigation()
}