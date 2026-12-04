# DAMFlix — Parte 8: Firestore, MVVM y API REST

App de catálogo de películas hecha con **Jetpack Compose** (Kotlin). En esta fase el catálogo deja de estar en Room y se guarda en la nube con **Cloud Firestore**, con CRUD completo en tiempo real. También he añadido una pantalla para buscar series en la API pública de **TVMaze** con **Retrofit** e importarlas a Firestore.

> Esta rama (`parte8`) contiene la octava actividad. Las anteriores están en `main` y `parte2`–`parte7`.

## Cómo ejecutarla

1. Clonar el repositorio y cambiar a la rama `parte8`:
   ```
   git clone https://github.com/Haise232/DAMFlix.git
   cd DAMFlix
   git checkout parte8
   ```
2. Abrir el proyecto en Android Studio y esperar a que sincronice Gradle.
3. Ejecutar la app en un emulador o en un móvil con conexión a Internet.

El archivo `google-services.json` ya está en `app/`, así que no hace falta configurar nada más.

---

## Requisitos de la actividad

### 1) Creación y vinculación de Firebase

- He creado el proyecto **DAMFlix-Cloud** en Firebase Console, sin Google Analytics.
- He activado **Cloud Firestore** en **modo de prueba**, con la ubicación `europe-southwest1 (Madrid)`.
- He registrado la app Android con el paquete `com.example.damflix8`. Después he descargado `google-services.json` y lo he puesto en `app/`, el método manual (opción B de la guía).
- En el `AndroidManifest.xml` he añadido el permiso:
  ```xml
  <uses-permission android:name="android.permission.INTERNET" />
  ```
- Dependencias, añadidas en `gradle/libs.versions.toml`, como el resto del proyecto:
  - Plugin `com.google.gms.google-services` 4.6.0, en el `build.gradle.kts` raíz y en el de `app`.
  - `firebase-bom` 33.7.0 + `firebase-firestore`.
  - `retrofit` 3.0.0 + `converter-gson` 3.0.0.
- He quitado Room y KSP porque los datos ya no se guardan en local.

La colección `peliculas` no se crea a mano: aparece sola al guardar la primera película.

### 2) Modelo de documento en la nube

`model/PeliculaCloud.kt`

```kotlin
data class PeliculaCloud(
    @DocumentId val id: String = "",
    val titulo: String = "",
    val director: String = "",
    val anio: Int = 0,
    val esVista: Boolean = false,
    val esFavorita: Boolean = false,
    val posterUrl: String = "",
)
```

- `@DocumentId` hace que Firestore meta en `id` el identificador del documento, que ahora es un `String` y no un `Int` como en Room.
- Todos los campos tienen valor por defecto porque Firestore necesita un constructor vacío para convertir el documento en objeto.

### 3) Repositorio reactivo CRUD

`data/FirestorePeliculaRepository.kt`, sobre la colección `peliculas`:

| Operación | Función | Cómo lo hace |
|---|---|---|
| Leer lista (tiempo real) | `observarPeliculas(): Flow<List<PeliculaCloud>>` | `addSnapshotListener` dentro de `callbackFlow`; el listener se quita en `awaitClose` |
| Leer por id | `obtenerPorId(id)` | `document(id).get().await()` |
| Crear | `guardarPelicula(pelicula)` | `add(pelicula).await()` |
| Actualizar parcial | `conmutarFavorito(pelicula)` | `update("esFavorita", !pelicula.esFavorita).await()` |
| Actualizar completo | `actualizarPelicula(pelicula)` | `set(pelicula).await()` |
| Eliminar | `eliminarPelicula(id)` | `document(id).delete().await()` |

Las operaciones puntuales son `suspend` y usan `.await()` para esperar a Firestore sin bloquear el hilo principal.

### 4) ViewModel y pantallas CRUD

**`ui/viewmodel/FirestorePeliculaViewModel.kt`**, con su factory en `FirestorePeliculaViewModelFactory.kt`:
- `listaPeliculas`: convierte el Flow del repositorio en `StateFlow` con `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())`.
- `peliculaSeleccionada`: la película que se está viendo en el detalle o editando en el formulario.
- Funciones `crearPelicula`, `editarPelicula`, `conmutarFavorito`, `borrarPelicula`, `cargarPeliculaPorId` y `limpiarSeleccion`, todas con `viewModelScope.launch`.

**Pantallas** (en `ui/screens/`):
- `ListaPeliculasCloudScreen`: **Mi Catálogo Nube**. Cada tarjeta tiene botones de favorito, editar y borrar; el borrado pide confirmación con un `AlertDialog`. Al pulsar la tarjeta se abre el detalle.
- `FormularioPeliculaCloudScreen`: un solo formulario para **alta y edición**. Sin `peliculaId` crea una película nueva; con `peliculaId` carga la película de Firestore, rellena los campos y al guardar la actualiza.
- `DetallePeliculaCloudScreen`: consulta el documento por su id y enseña un `CircularProgressIndicator` mientras carga.

### 5) Capa de red y mappers

En `data/remote/`:
- `ApiClient.kt`: un `object` (Singleton) con Retrofit creado `by lazy`, Gson y `BASE_URL = "https://api.tvmaze.com/"`.
- `PeliculaDto.kt`: los DTO `PeliculaDto`, `NetworkDto`, `ImageDto` y `SearchResultDto` con `@SerializedName`, más el mapper:
  ```kotlin
  fun PeliculaDto.toDomain(): PeliculaCloud
  ```
  El mapper coge el año de `premiered`, la cadena de `network.name` (TVMaze no tiene director) y la carátula de `image.medium`.

### 6) Endpoints y resiliencia en el ViewModel

`PeliculaApiService.kt`:
```kotlin
@GET("shows")
suspend fun obtenerCatalogoRemoto(): List<PeliculaDto>

@GET("search/shows")
suspend fun buscarProducciones(@Query("q") consulta: String): List<SearchResultDto>
```

`ui/viewmodel/ExplorarViewModel.kt`, con su factory en `ExplorarViewModelFactory.kt`:
- Estados inmutables en `ExplorarUiState` (interfaz sellada): `Cargando`, `Exito(peliculas)` y `Error(mensajeResId)`.
- Cada llamada va en un `try-catch` que separa:
  - `IOException`: no hay red (modo avión, sin cobertura...) → `R.string.error_sin_conexion`.
  - `HttpException`: el servidor responde con error (404, 500...) → `R.string.error_servidor_http`.
- `reintentar()` repite la última búsqueda, o el catálogo inicial si no había ninguna.
- `importarAFirestore(pelicula)` guarda la serie usando el repositorio de Firestore.

### 7) Pantalla Explorar Online

`PantallaExplorarScreen`, que es un destino nuevo del `ModalNavigationDrawer`:
- Barra de búsqueda: busca al pulsar la lupa o el botón de buscar del teclado.
- `Cargando`: indicador de carga.
- `Error`: mensaje en rojo y botón **Reintentar**.
- `Exito`: lista de series con un botón **Guardar** que la importa a Firestore y lleva al catálogo.

### Navegación

En `ui/navigation/Ruta.kt` y `AppDAMFlixMainScreen.kt`:
- Menú lateral: Inicio, Mi Catálogo Nube, Añadir Película, Explorar Online y Perfil.
- Rutas con parámetro `String`: `detalle/{peliculaId}` y `editar/{peliculaId}`, con `NavType.StringType`.
- Las pantallas no reciben el `navController`, solo lambdas (event hoisting); la navegación se hace en el `NavHost`.

### Sin cadenas hardcodeadas

Todos los textos de pantallas, menú y botones están en `res/values/strings.xml` y se usan con `stringResource()`. Los errores del ViewModel se guardan como id de recurso (`@StringRes Int`), así el texto se resuelve en la pantalla.

---

## Pruebas realizadas

Probado en el emulador (Medium Phone):

- [x] Explorar Online carga el catálogo de TVMaze.
- [x] Buscar "batman" devuelve resultados.
- [x] Al guardar una serie aparece en Mi Catálogo Nube al momento.
- [x] Marcar y quitar favorito (update parcial).
- [x] Pantalla de detalle con los datos del documento.
- [x] Editar película y marcarla como vista (update completo).
- [x] Borrar con diálogo de confirmación.
- [x] Alta manual desde el formulario; el documento aparece en la consola de Firestore, colección `peliculas`.

## Nota sobre las reglas de Firestore

El modo de prueba dura 30 días. Si pasado ese tiempo la app da `PERMISSION_DENIED`, hay que poner estas reglas en la pestaña **Reglas** de Firestore:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true; // solo para pruebas en clase
    }
  }
}
```

## Tecnologías

Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, Coroutines, Flow/StateFlow, Firebase (BOM 33.7.0) + Cloud Firestore, Retrofit 3.0.0 + Gson.
