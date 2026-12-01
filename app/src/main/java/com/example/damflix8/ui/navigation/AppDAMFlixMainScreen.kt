package com.example.damflix8.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.damflix8.R
import com.example.damflix8.ui.screens.DetallePeliculaCloudScreen
import com.example.damflix8.ui.screens.FormularioPeliculaCloudScreen
import com.example.damflix8.ui.screens.ListaPeliculasCloudScreen
import com.example.damflix8.ui.screens.PantallaExplorarScreen
import com.example.damflix8.ui.screens.PantallaInicio
import com.example.damflix8.ui.screens.Perfil
import com.example.damflix8.ui.viewmodel.ExplorarViewModel
import com.example.damflix8.ui.viewmodel.FirestorePeliculaViewModel
import kotlinx.coroutines.launch

private val opcionesMenu = listOf(Ruta.Inicio, Ruta.Catalogo, Ruta.Formulario, Ruta.Explorar, Ruta.Perfil)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDAMFlixMainScreen(
    firestoreViewModel: FirestorePeliculaViewModel,
    explorarViewModel: ExplorarViewModel,
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route
    val peliculas by firestoreViewModel.listaPeliculas.collectAsStateWithLifecycle()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                    Text(
                        text = stringResource(R.string.drawer_cabecera),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                opcionesMenu.forEach { opcion ->
                    val etiqueta = stringResource(opcion.label)
                    NavigationDrawerItem(
                        icon = { Icon(opcion.icon, contentDescription = etiqueta) },
                        label = { Text(etiqueta) },
                        selected = rutaActual == opcion.path,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            if (rutaActual != opcion.path) {
                                navController.navegarADestino(opcion)
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.titulo_app),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = stringResource(R.string.abrir_menu)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Ruta.Inicio.path,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Ruta.Inicio.path) {
                    PantallaInicio(
                        totalPeliculas = peliculas.size,
                        totalFavoritas = peliculas.count { it.esFavorita },
                        onVerCatalogo = { navController.navegarADestino(Ruta.Catalogo) },
                        onAnadir = { navController.navegarADestino(Ruta.Formulario) }
                    )
                }

                // Catálogo de Firestore: la pantalla solo avisa con el id y aquí se navega
                composable(Ruta.Catalogo.path) {
                    ListaPeliculasCloudScreen(
                        viewModel = firestoreViewModel,
                        onPeliculaClick = { id -> navController.navigate(Ruta.Detalle.crearRuta(id)) },
                        onEditarClick = { id -> navController.navigate(Ruta.Editar.crearRuta(id)) }
                    )
                }

                // Alta: formulario sin id
                composable(Ruta.Formulario.path) {
                    FormularioPeliculaCloudScreen(
                        viewModel = firestoreViewModel,
                        onOperacionCompletada = { navController.navegarADestino(Ruta.Catalogo) }
                    )
                }

                // Edición: mismo formulario pero recibiendo el id del documento
                composable(
                    route = Ruta.Editar.path,
                    arguments = listOf(navArgument("peliculaId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val peliculaId = backStackEntry.arguments?.getString("peliculaId") ?: ""
                    FormularioPeliculaCloudScreen(
                        peliculaId = peliculaId,
                        viewModel = firestoreViewModel,
                        onOperacionCompletada = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Ruta.Detalle.path,
                    arguments = listOf(navArgument("peliculaId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val peliculaId = backStackEntry.arguments?.getString("peliculaId") ?: ""
                    DetallePeliculaCloudScreen(
                        peliculaId = peliculaId,
                        viewModel = firestoreViewModel,
                        onVolver = { navController.popBackStack() }
                    )
                }

                // API REST de TVMaze
                composable(Ruta.Explorar.path) {
                    PantallaExplorarScreen(
                        viewModel = explorarViewModel,
                        onPeliculaImportada = { navController.navegarADestino(Ruta.Catalogo) }
                    )
                }

                composable(Ruta.Perfil.path) {
                    Perfil(
                        totalVistas = peliculas.count { it.esVista },
                        totalFavoritas = peliculas.count { it.esFavorita }
                    )
                }
            }
        }
    }
}

private fun NavHostController.navegarADestino(ruta: Ruta) {
    navigate(ruta.path) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
