# DAMFlix — Parte 8: Firestore, MVVM y API REST

App de catálogo de películas hecha con **Jetpack Compose** (Kotlin). En esta fase el catálogo deja de estar en Room y pasa a guardarse en la nube con **Cloud Firestore** (CRUD completo en tiempo real). Además se añade una pantalla para buscar series en la API pública de **TVMaze** con **Retrofit** e importarlas a Firestore.

> Esta rama (`parte8`) contiene la octava actividad. Las anteriores están en `main` y `parte2`–`parte7`.

## Configuración de Firebase

1. Crear el proyecto `DAMFlix-Cloud` en Firebase Console y activar Cloud Firestore en modo de prueba.
2. Registrar la app Android con el paquete `com.example.damflix8`.
3. Descargar `google-services.json` y copiarlo dentro de la carpeta `app/`.

La colección `peliculas` se crea sola al guardar la primera película.

## Qué hace

### Firestore (CRUD)
- **Modelo:** `PeliculaCloud` con `@DocumentId` para el id (`String`) y valores por defecto en todos los campos (también `posterUrl`).
- **Repositorio:** `FirestorePeliculaRepository`:
  - `observarPeliculas()` → `addSnapshotListener` dentro de `callbackFlow` (lista en tiempo real).
  - `obtenerPorId()`, `guardarPelicula()`, `conmutarFavorito()` (update parcial), `actualizarPelicula()` (`set`) y `eliminarPelicula()`, todas `suspend` con `.await()`.
- **ViewModel:** `FirestorePeliculaViewModel` (+ factory) convierte el Flow en `StateFlow` con `stateIn()` y guarda la película seleccionada para el detalle y la edición.
- **Pantallas:**
  - `ListaPeliculasCloudScreen`: catálogo con botones de favorito, editar y borrar (con diálogo de confirmación).
  - `FormularioPeliculaCloudScreen`: un solo formulario para alta y edición (si recibe `peliculaId` carga la película y actualiza).
  - `DetallePeliculaCloudScreen`: consulta el documento por id.

### API REST (Retrofit + TVMaze)
- **Red:** `ApiClient` (`object` + `by lazy`) con Retrofit y Gson apuntando a `https://api.tvmaze.com/`.
- **DTOs y mapper:** `PeliculaDto`, `NetworkDto`, `ImageDto`, `SearchResultDto` y la función de extensión `toDomain()` que los convierte en `PeliculaCloud`.
- **Endpoints:** `GET shows` (catálogo inicial) y `GET search/shows?q=...` (búsqueda) en `PeliculaApiService`.
- **ViewModel:** `ExplorarViewModel` con los estados `Cargando`, `Exito` y `Error` (`ExplorarUiState`). Se captura por separado `IOException` (sin red) y `HttpException` (error del servidor).
- **Pantalla Explorar Online:** buscador, indicador de carga, mensaje de error con botón de reintentar y botón para guardar cada serie en Firestore.

### Navegación
- Nuevo destino **Explorar Online** en el `ModalNavigationDrawer`.
- Rutas `detalle/{peliculaId}` y `editar/{peliculaId}` con `NavType.StringType`.
- Ninguna pantalla recibe el `navController`, solo lambdas (event hoisting).
- Todos los textos salen de `strings.xml` con `stringResource()`.

## Tecnologías

Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, Coroutines, Flow/StateFlow, Firebase (BOM 33.7.0) + Cloud Firestore, Retrofit 3.0.0 + Gson.
Se ha quitado Room y KSP porque los datos ahora están en Firestore.
