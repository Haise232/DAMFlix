package com.example.damflix8.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.damflix8.R

sealed class Ruta(val path: String, @StringRes val label: Int, val icon: ImageVector) {
    data object Inicio : Ruta("inicio", R.string.nav_inicio, Icons.Filled.Home)
    data object Catalogo : Ruta("catalogo", R.string.nav_catalogo, Icons.AutoMirrored.Filled.List)
    data object Formulario : Ruta("alta", R.string.nav_anadir, Icons.Filled.Add)
    data object Explorar : Ruta("explorar", R.string.nav_explorar, Icons.Filled.Public)
    data object Perfil : Ruta("perfil", R.string.nav_perfil, Icons.Filled.Person)

    // Rutas con parámetro: ahora el id es el String del documento de Firestore
    data object Detalle : Ruta("detalle/{peliculaId}", R.string.nav_detalle, Icons.Filled.Info) {
        fun crearRuta(peliculaId: String) = "detalle/$peliculaId"
    }

    data object Editar : Ruta("editar/{peliculaId}", R.string.titulo_editar_pelicula, Icons.Filled.Edit) {
        fun crearRuta(peliculaId: String) = "editar/$peliculaId"
    }
}
