package com.example.proyecto_final_eventia.ui.map

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.ui.components.ErrorContent
import com.example.proyecto_final_eventia.ui.components.LoadingContent
import com.example.proyecto_final_eventia.util.formatEventDate
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Locale

// Respeta la política de OSM: limita conexiones y desactiva descargas preventivas o masivas.
internal val OSM_TILE_SOURCE = XYTileSource(
    "OpenStreetMap", 0, 19, 256, ".png",
    arrayOf("https://tile.openstreetmap.org/"),
    "© OpenStreetMap contributors",
    TileSourcePolicy(
        2,
        TileSourcePolicy.FLAG_NO_BULK or
            TileSourcePolicy.FLAG_NO_PREVENTIVE or
            TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL
    )
)

@OptIn(ExperimentalMaterial3Api::class)
// Combina OpenStreetMap, permisos de ubicación, filtros y selección de eventos.
@Composable
fun MapScreen(
    onEventClick: (Int) -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val scaffoldState = rememberBottomSheetScaffoldState()
    val nearbyEvents = remember(state.filteredEvents, state.userLocation) {
        state.userLocation?.let { location ->
            state.filteredEvents.sortedBy { event ->
                distanceBetweenKm(location.latitude, location.longitude, event.venue.lat!!, event.venue.lng!!)
            }
        } ?: state.filteredEvents
    }
    val context = LocalContext.current
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) requestCurrentLocation(context, viewModel)
        else viewModel.onLocationUnavailable("Permiso de ubicación denegado. El mapa sigue disponible.")
    }

    LaunchedEffect(state.selectedEvent) {
        if (state.selectedEvent != null) scaffoldState.bottomSheetState.expand()
        else scaffoldState.bottomSheetState.partialExpand()
    }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        topBar = { TopAppBar(title = { Text("Mapa") }) },
        sheetPeekHeight = 0.dp,
        sheetContent = {
            state.selectedEvent?.let { selected ->
                EventBottomSheet(
                    event = selected,
                    userLocation = state.userLocation,
                    samePlaceEvents = state.filteredEvents.filter {
                        it.venue.lat == selected.venue.lat && it.venue.lng == selected.venue.lng
                    },
                    onEventClick = onEventClick
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { viewModel.onCategorySelected(null) },
                        label = { Text("Todos") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                items(state.categories, key = { it.id }) { category ->
                    FilterChip(
                        selected = state.selectedCategory?.id == category.id,
                        onClick = {
                            viewModel.onCategorySelected(
                                if (state.selectedCategory?.id == category.id) null else category
                            )
                        },
                        label = { Text(category.name) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                item {
                    OutlinedButton(
                        onClick = {
                            val hasPermission = listOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ).any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
                            if (hasPermission) requestCurrentLocation(context, viewModel)
                            else locationPermissionLauncher.launch(arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ))
                        },
                        modifier = Modifier.padding(start = 4.dp)
                    ) { Text("Cerca de mí") }
                }
            }
            state.locationMessage?.let { message ->
                Text(message, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
            state.userLocation?.let { location ->
                LazyRow(contentPadding = PaddingValues(horizontal = 12.dp)) {
                    items(nearbyEvents, key = { it.id }) { event ->
                        val distance = distanceBetweenKm(
                            location.latitude, location.longitude, event.venue.lat!!, event.venue.lng!!
                        )
                        TextButton(onClick = { viewModel.onEventSelected(event) }) {
                            Text("${event.title} · ${formatDistance(distance)}")
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                when {
                    state.isLoading -> LoadingContent()
                    state.error != null -> ErrorContent(message = state.error!!, onRetry = viewModel::loadData)
                    else -> {
                        OsmdroidMapView(
                            events = nearbyEvents,
                            viewport = state.viewport,
                            userLocation = state.userLocation,
                            onEventClick = viewModel::onEventSelected,
                            onViewportChanged = viewModel::onViewportChanged
                        )
                        if (state.filteredEvents.isEmpty()) {
                            Text(
                                "No hay eventos con ubicación para este filtro",
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .background(Color.White.copy(alpha = 0.9f))
                                    .padding(12.dp),
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            "© OpenStreetMap contributors",
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                                .background(Color.White.copy(alpha = 0.88f))
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            color = Color.DarkGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

// Envuelve MapView de osmdroid dentro de Compose y sincroniza marcadores/viewport.
@Composable
private fun OsmdroidMapView(
    events: List<Event>,
    viewport: MapViewport?,
    userLocation: UserMapLocation?,
    onEventClick: (Event) -> Unit,
    onViewportChanged: (MapViewport) -> Unit
) {
    AndroidView(
        factory = { context ->
            Configuration.getInstance().apply {
                userAgentValue = "Eventia Android (${context.packageName})"
                // filesDir conserva las teselas visitadas también si Android limpia el caché temporal.
                val mapStorage = java.io.File(context.filesDir, "osmdroid")
                osmdroidBasePath = mapStorage
                osmdroidTileCache = java.io.File(mapStorage, "tiles")
            }
            MapView(context).apply {
                setTileSource(OSM_TILE_SOURCE)
                setMultiTouchControls(true)
                // ViewModel conserva centro y zoom cuando Compose recrea el mapa por rotación.
                val first = events.firstOrNull()
                val center = viewport ?: first?.let {
                    MapViewport(it.venue.lat!!, it.venue.lng!!, 13.0)
                } ?: MapViewport(-17.39, -66.16, 13.0)
                controller.setZoom(center.zoom)
                controller.setCenter(
                    GeoPoint(center.latitude, center.longitude)
                )
                addMapListener(object : MapListener {
                    private fun reportViewport() {
                        val mapCenter = mapCenter
                        onViewportChanged(MapViewport(mapCenter.latitude, mapCenter.longitude, zoomLevelDouble))
                    }

                    override fun onScroll(event: ScrollEvent?): Boolean {
                        reportViewport()
                        return true
                    }

                    override fun onZoom(event: ZoomEvent?): Boolean {
                        reportViewport()
                        return true
                    }
                })
            }
        },
        update = { map ->
            val previous = map.tag as? MapRenderState
            if (previous?.events != events || previous.userLocation != userLocation) {
                map.overlays.clear()
                events.forEach { event ->
                    val marker = Marker(map).apply {
                        position = GeoPoint(event.venue.lat!!, event.venue.lng!!)
                        title = event.title
                        snippet = buildString {
                            append(event.venue.name)
                            userLocation?.let {
                                val km = distanceBetweenKm(it.latitude, it.longitude, event.venue.lat!!, event.venue.lng!!)
                                append(" · ${formatDistance(km)} de ti")
                            }
                        }
                        setOnMarkerClickListener { _, _ ->
                            onEventClick(event)
                            true
                        }
                    }
                    map.overlays.add(marker)
                }
                userLocation?.let { location ->
                    map.overlays.add(Marker(map).apply {
                        position = GeoPoint(location.latitude, location.longitude)
                        title = "Tu ubicación"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    })
                }
            }
            if (viewport != null && viewport != previous?.viewport) {
                map.controller.setZoom(viewport.zoom)
                map.controller.setCenter(GeoPoint(viewport.latitude, viewport.longitude))
            }
            map.tag = MapRenderState(events, userLocation, viewport ?: previous?.viewport)
            map.invalidate()
        },
        modifier = Modifier.fillMaxSize().clipToBounds()
    )
}

// Muestra el evento seleccionado desde un marcador y permite abrir su detalle.
@Composable
private fun EventBottomSheet(
    event: Event,
    userLocation: UserMapLocation?,
    samePlaceEvents: List<Event>,
    onEventClick: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(event.title, style = MaterialTheme.typography.titleMedium)
        Text(formatEventDate(event.startsAt), style = MaterialTheme.typography.bodySmall)
        Text(event.venue.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        userLocation?.let { location ->
            val km = distanceBetweenKm(location.latitude, location.longitude, event.venue.lat!!, event.venue.lng!!)
            Text("A ${formatDistance(km)} de ti", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary)
        }
        if (samePlaceEvents.size > 1) {
            Text("Más eventos en este lugar", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items(samePlaceEvents.filterNot { it.id == event.id }, key = { it.id }) { other ->
                    TextButton(onClick = { onEventClick(other.id) }) { Text(other.title) }
                }
            }
        }
        TextButton(onClick = { onEventClick(event.id) }) { Text("Ver detalle") }
    }
}

private data class MapRenderState(
    val events: List<Event>,
    val userLocation: UserMapLocation?,
    val viewport: MapViewport?
)

// Solicita la ubicación al proveedor del dispositivo y la entrega al MapViewModel.
private fun requestCurrentLocation(context: Context, viewModel: MapViewModel) {
    val hasPermission = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ).any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    if (!hasPermission) {
        viewModel.onLocationUnavailable("Activa el permiso de ubicación para buscar eventos cercanos.")
        return
    }

    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
    if (providers.isEmpty()) {
        viewModel.onLocationUnavailable("Activa la ubicación del dispositivo e inténtalo de nuevo.")
        return
    }
    fun requestFromProvider(index: Int) {
        if (index >= providers.size) {
            viewModel.onLocationUnavailable("No se pudo obtener tu ubicación. Inténtalo otra vez.")
            return
        }
        try {
            manager.getCurrentLocation(providers[index], CancellationSignal(), context.mainExecutor) { location ->
                if (location == null) requestFromProvider(index + 1)
                else viewModel.onUserLocationFound(location.latitude, location.longitude)
            }
        } catch (_: SecurityException) {
            viewModel.onLocationUnavailable("No se pudo acceder a la ubicación. El mapa sigue disponible.")
        } catch (_: IllegalArgumentException) {
            requestFromProvider(index + 1)
        }
    }
    requestFromProvider(0)
}

private fun formatDistance(distanceKm: Double): String =
    if (distanceKm < 1) "${(distanceKm * 1000).toInt()} m"
    else String.format(Locale.getDefault(), "%.1f km", distanceKm)
