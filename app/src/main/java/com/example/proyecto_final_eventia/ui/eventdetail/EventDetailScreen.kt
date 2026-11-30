package com.example.proyecto_final_eventia.ui.eventdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.proyecto_final_eventia.ui.components.ErrorContent
import com.example.proyecto_final_eventia.ui.components.LoadingContent
import com.example.proyecto_final_eventia.ui.components.openMapDirections
import com.example.proyecto_final_eventia.util.formatEventDate
import com.example.proyecto_final_eventia.util.hasValidCoordinates
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
// Presenta el detalle y conecta botones con acciones del ViewModel o navegación.
@Composable
fun EventDetailScreen(
    onBack: () -> Unit,
    onVenueClick: (Int) -> Unit,
    onLoginRequired: () -> Unit,
    viewModel: EventDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.attendanceMessage) {
        state.attendanceMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearAttendanceMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.event?.title ?: "Evento") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::toggleFavorite) {
                        Icon(
                            imageVector = if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (state.isFavorite) "Quitar favorito" else "Agregar favorito",
                            tint = if (state.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                state.isLoading && state.event == null -> LoadingContent()
                state.error != null && state.event == null -> ErrorContent(
                    message = state.error!!,
                    onRetry = viewModel::retryLoadEvent
                )
                state.event != null -> EventDetailContent(
                    state = state,
                    onVenueClick = onVenueClick,
                    onAttend = {
                        if (!state.isLoggedIn) onLoginRequired()
                        else viewModel.attendEvent()
                    },
                    onCancelAttendance = viewModel::cancelAttendance,
                    onDirections = {
                        val event = state.event!!
                        if (!openMapDirections(context, event.venue.lat!!, event.venue.lng!!, event.venue.name)) {
                            scope.launch { snackbarHostState.showSnackbar("No hay una aplicación de mapas disponible.") }
                        }
                    }
                )
            }
        }
    }
}
// Contenido visual del evento una vez que el estado ya tiene sus datos.
@Composable
private fun EventDetailContent(
    state: EventDetailUiState,
    onVenueClick: (Int) -> Unit,
    onAttend: () -> Unit,
    onCancelAttendance: () -> Unit,
    onDirections: () -> Unit
) {
    val event = state.event!!

    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        if (state.isOffline) {
            androidx.compose.material3.Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Sin conexión · mostrando el último detalle guardado",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        if (!event.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = event.imageUrl,
                contentDescription = event.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(event.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                event.category.name,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                formatEventDate(event.startsAt),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            eventDescriptionForDisplay(event)?.let { description ->
                Text(description, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    eventCapacityLabel(event, state.isOffline),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(4.dp))
                androidx.compose.material3.TextButton(
                    onClick = { onVenueClick(event.venue.id) },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Text(
                        event.venue.name,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (hasValidCoordinates(event.venue.lat, event.venue.lng)) {
                OutlinedButton(onClick = onDirections, modifier = Modifier.fillMaxWidth()) {
                    Text("Cómo llegar")
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(24.dp))

            if (state.isAttending) {
                OutlinedButton(
                    onClick = onCancelAttendance,
                    enabled = !state.isLoading && !state.isOffline,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Cancelar inscripción") }
            } else {
                Button(
                    onClick = onAttend,
                    enabled = !state.isLoading && !state.isOffline && event.availableSpots > 0,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        when {
                            state.isOffline -> "Conectate para inscribirte"
                            !state.isLoggedIn -> "Iniciar sesión para inscribirte"
                            event.availableSpots == 0 -> "Sin lugares disponibles"
                            else -> "Inscribirse"
                        }
                    )
                }
            }
        }
    }
}
