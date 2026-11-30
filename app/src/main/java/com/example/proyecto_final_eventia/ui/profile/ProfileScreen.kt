package com.example.proyecto_final_eventia.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyecto_final_eventia.ui.components.EmptyContent
import com.example.proyecto_final_eventia.ui.components.ErrorContent
import com.example.proyecto_final_eventia.ui.components.EventCard
import com.example.proyecto_final_eventia.ui.components.LoadingContent
import com.example.proyecto_final_eventia.ui.favorites.FavoritesViewModel

@OptIn(ExperimentalMaterial3Api::class)
// Muestra datos de cuenta, pestañas de inscripciones y acción para cerrar sesión.
@Composable
fun ProfileScreen(
    onEventClick: (Int) -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
    favoritesViewModel: FavoritesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val favoriteIds by favoritesViewModel.favoriteIds.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAttendances()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi perfil") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (!state.isLoggedIn) {
                EmptyContent(
                    message = "Iniciá sesión para ver tu perfil e inscripciones.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                state.user?.let { user ->
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(user.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            user.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TabRow(selectedTabIndex = state.selectedTab) {
                    Tab(
                        selected = state.selectedTab == 0,
                        onClick = { viewModel.onTabSelected(0) },
                        text = { Text("Próximos (${state.upcomingEvents.size})") }
                    )
                    Tab(
                        selected = state.selectedTab == 1,
                        onClick = { viewModel.onTabSelected(1) },
                        text = { Text("Pasados (${state.pastEvents.size})") }
                    )
                }

                val displayedEvents = if (state.selectedTab == 0) state.upcomingEvents else state.pastEvents

                when {
                    state.isLoading -> LoadingContent(modifier = Modifier.weight(1f))
                    state.error != null -> ErrorContent(
                        message = state.error!!,
                        onRetry = viewModel::loadAttendances,
                        modifier = Modifier.weight(1f)
                    )
                    displayedEvents.isEmpty() -> EmptyContent(
                        message = if (state.selectedTab == 0) "No tenés eventos próximos." else "No tenés eventos pasados.",
                        modifier = Modifier.weight(1f)
                    )
                    else -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(displayedEvents, key = { it.id }) { event ->
                            EventCard(
                                event = event,
                                isFavorite = event.id in favoriteIds,
                                onClick = { onEventClick(event.id) },
                                onFavoriteToggle = { favoritesViewModel.toggleFavorite(event) }
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }

                Button(
                    onClick = {
                        viewModel.logout()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) { Text("Cerrar sesión") }
            }
        }
    }
}
