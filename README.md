# Eventia

Aplicación Android para descubrir eventos y lugares, consultar detalles, guardar favoritos, inscribirse a eventos y ubicarlos en un mapa. Es el proyecto final de **Programación de Aplicaciones Móviles 1**.

## Alcance del repositorio

Este repositorio contiene el **cliente Android** de Eventia. La aplicación consume la API REST proporcionada para la asignatura en `https://eventia.jmacboy.dev/api/`; la API y sus datos son administrados por el curso. El código de este repositorio no implementa una API propia.

## Requisitos y versiones

| Componente | Versión / requisito |
|---|---|
| Android Studio | Versión compatible con Android Gradle Plugin 9.3.3 |
| JDK para ejecutar Gradle | 17 o superior |
| JVM objetivo del código Android | Java 11 (`sourceCompatibility`, `targetCompatibility` y toolchain de Kotlin) |
| Gradle Wrapper | 9.5.0 |
| Android Gradle Plugin | 9.3.3 |
| Kotlin | 2.2.10 |
| `compileSdk` / `targetSdk` | 37 / 37 |
| `minSdk` | 31 (Android 12) |
| Jetpack Compose BOM | 2026.02.01 |
| Hilt | 2.60.1 |
| Retrofit / Gson converter | 2.11.0 |
| OkHttp logging interceptor | 4.12.0 |
| Room | 2.7.1 |
| DataStore Preferences | 1.1.5 |
| Navigation Compose | 2.9.0 |
| Coil Compose | 2.7.0 |
| osmdroid | 6.1.20 |
| Coroutines | 1.10.2 |

Las versiones de librerías se centralizan en `gradle/libs.versions.toml`. El Wrapper fija la versión de Gradle para que el proyecto use la misma distribución al compilar.

## Configurar y ejecutar

1. Clona o descarga este repositorio y ábrelo en Android Studio.
2. Configura el **Gradle JDK en 17 o superior** y espera a que termine la sincronización.
3. Conecta un dispositivo o inicia un emulador con Android 12 (API 31) o posterior.
4. Ejecuta la configuración `app` con **Run**.

También se puede compilar desde PowerShell, en la carpeta del proyecto:

```powershell
.\gradlew.bat assembleDebug
```

La aplicación ya apunta a la API publicada para el curso. La URL base está en `app/src/main/java/com/example/proyecto_final_eventia/di/NetworkModule.kt`:

```kotlin
private const val BASE_URL = "https://eventia.jmacboy.dev/api/"
```

Para probar inicio de sesión o registro, usa las credenciales de prueba publicadas en la plataforma de la asignatura, o crea una cuenta desde la aplicación. **No se incluyen credenciales personales en este repositorio.** Las llamadas autenticadas usan un token Bearer; si la API responde `401`, la aplicación limpia la sesión y vuelve a Login sin cerrarse.

No se requiere una clave de Google Maps ni configuración de facturación.

## Funcionalidades

- Catálogo de eventos y lugares obtenido de la API, con estados de carga, error y lista vacía.
- Búsqueda por nombre y filtro por categoría que se pueden combinar y limpiar.
- Detalle de eventos y lugares, navegación entre ambos y acceso a indicaciones mediante una aplicación de mapas disponible.
- Favoritos persistentes, consulta sin conexión y acceso al último catálogo/detalle disponible en caché.
- Registro, inicio y cierre de sesión; la sesión se conserva al volver a abrir la aplicación.
- Inscripción y cancelación de asistencia, con manejo de falta de cupos y de sesión expirada.
- Mapa con eventos que tienen coordenadas válidas, filtro por categoría y búsqueda opcional de eventos cercanos mediante ubicación del dispositivo.

## Arquitectura

La aplicación sigue **MVVM** y separa presentación, dominio y acceso a datos. La interfaz observa estado con `StateFlow`. Los ViewModels dependen de contratos del dominio, mientras que Hilt enlaza esos contratos con repositorios concretos. La capa de datos consulta la API con Retrofit, guarda caché y favoritos con Room, y mantiene la sesión con DataStore. Los DTOs de red se convierten a modelos de dominio antes de llegar a la interfaz.

```mermaid
flowchart LR
    UI[Jetpack Compose] --> VM[ViewModels]
    VM --> DOMAIN[Modelos y contratos de dominio]
    DOMAIN --> REPO[Repositorios]
    REPO --> API[Retrofit / API REST del curso]
    REPO --> ROOM[Room: caché y favoritos]
    REPO --> STORE[DataStore: sesión]
    HILT[Hilt] -. inyecta .-> VM
    HILT -. enlaza .-> REPO
```

### Organización principal del código

```text
app/src/main/java/com/example/proyecto_final_eventia/
├── data/
│   ├── local/          Room, DAOs, entidades y almacenamiento de sesión
│   ├── remote/         Retrofit, API, DTOs e interceptor de autenticación
│   └── repository/     Implementaciones de los repositorios
├── di/                 Configuración de red, base de datos e inyección Hilt
├── domain/
│   ├── model/          Modelos Event, Venue, Category y User
│   └── repository/     Contratos que usa la capa de presentación
├── navigation/         Rutas y navegación Compose
├── ui/
│   ├── auth/           Registro e inicio de sesión
│   ├── explore/        Catálogo, búsqueda y filtros
│   ├── eventdetail/    Detalle e inscripción a eventos
│   ├── venuedetail/    Detalle de lugares
│   ├── favorites/      Favoritos
│   ├── map/            Mapa y marcadores
│   ├── profile/        Perfil y asistencias
│   └── components/     Componentes reutilizables
└── util/               Utilidades compartidas
```

**Flujo de datos:** una pantalla Compose envía acciones a su ViewModel; este llama a un contrato de repositorio. La implementación obtiene o actualiza datos de la API y, cuando corresponde, persiste información en Room o DataStore. El nuevo estado se emite a la pantalla. Hilt configura e inyecta las dependencias desde `di/`.

## Mapa y ubicación

El mapa se implementa con **osmdroid** y teselas raster de OpenStreetMap. Muestra la atribución **© OpenStreetMap contributors**, usa una identificación estable de la aplicación y limita las solicitudes a la zona visible. La app filtra coordenadas ausentes o inválidas antes de crear marcadores. Al seleccionar un marcador se puede abrir el detalle del evento.

Las indicaciones se delegan a una aplicación de mapas instalada en el dispositivo. No se necesita clave de Google Maps. Las teselas se solicitan por HTTPS a `https://tile.openstreetmap.org/{z}/{x}/{y}.png`; el servicio público de teselas tiene capacidad limitada y sus condiciones de disponibilidad pueden cambiar. osmdroid conserva en el almacenamiento persistente de la aplicación las teselas que ya se visitaron, para que sigan disponibles en modo avión. No hay descarga masiva ni selección de áreas completas; verificar manualmente el mapa en modo avión tras cargar la zona con conexión. El botón **Cerca de mí** solicita permiso al tocarlo, centra el mapa y muestra distancias; si se deniega, el resto del mapa sigue funcionando.

## Verificación

Comandos para las comprobaciones automáticas:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat assembleDebug
```

`connectedDebugAndroidTest` necesita un emulador o dispositivo conectado. También se puede instalar la compilación de depuración desde Android Studio.

### Escenarios revisados

| Escenario | Verificación / resultado |
|---|---|
| Catálogo, búsqueda y categoría | Se combinaron nombre y categoría, y se limpiaron ambos filtros. |
| Imágenes de lugares | Tarjetas y detalle muestran las imágenes que devuelve la API y un marcador alternativo si falta la URL o falla la descarga; comprobado visualmente en el emulador. |
| Detalles y navegación | Se abrieron detalles de evento y lugar, se navegó entre ellos y se regresó al catálogo. |
| Mapa | Se comprobaron teselas y atribución OSM, marcadores, filtro por categoría, apertura de detalle e indicaciones externas. |
| Eventos cercanos | Permiso concedido, centro del mapa y distancias comprobados en emulador; el cálculo tiene prueba unitaria. Falta probar manualmente la denegación. |
| Registro e inicio de sesión | Se comprobó validación de formato de correo, acceso y persistencia de sesión al volver a abrir la app. |
| Cierre de sesión y sesión expirada | Se cerró sesión manualmente. Para el caso `401`, se usó un token ficticio; la app volvió a Login y permitió iniciar sesión nuevamente. |
| Inscripción | Se canceló una inscripción existente y se volvió a inscribir; el detalle y Perfil reflejaron el cambio. |
| Evento sin cupos / conflicto `409` | Se verificó el tratamiento del conflicto mediante prueba instrumentada con repositorio simulado; no se alteró la disponibilidad de eventos reales. |
| Modo avión | Catálogo y detalle guardado verificados sin conexión. Las teselas del mapa se guardan de forma persistente; la navegación del mapa en modo avión queda pendiente de una comprobación visual específica. |
| Favoritos sin conexión | Un favorito guardado permaneció disponible en Favoritos después de cerrar y volver a abrir la app. |
| Rotación | En la pantalla Mapa, al rotar a horizontal y volver a vertical, mapa, marcadores y navegación siguieron visibles. |
| Coordenadas y fechas | Pruebas unitarias cubren coordenadas no válidas y conversión de fechas a la zona `America/La_Paz`. |

La prueba unitaria del cálculo geográfico de distancia y la compilación `assembleDebug` finalizaron correctamente en esta actualización. En la revisión registrada el **27/11/2026**, finalizaron correctamente 34 pruebas unitarias y 7 pruebas instrumentadas conectadas. Los escenarios manuales se comprobaron en el emulador; el caso de modo avión también cuenta con las capturas aportadas durante la revisión. Las pruebas de falta de cupos y ausencia de una app de mapas usan dobles de prueba porque no había un evento agotado o una configuración de dispositivo apropiada para alterar datos reales.

## Entregables de demostración

La etiqueta Git `v1.0` y el video de demostración de 3 a 4 minutos se prepararán al cierre de la entrega. No forman parte de este repositorio todavía.
