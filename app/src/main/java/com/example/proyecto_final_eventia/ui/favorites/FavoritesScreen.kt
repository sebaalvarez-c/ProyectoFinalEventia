package com.example.proyecto_final_eventia.ui.favorites

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyecto_final_eventia.ui.components.EmptyContent
import com.example.proyecto_final_eventia.ui.components.EventCard

@OptIn(ExperimentalMaterial3Api::class)
// Observa la lista local de favoritos y permite abrir/quitar eventos.
@Composable
fun FavoritesScreen(
    onEventClick: (Int) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.showUndo) {
        if (state.showUndo) {
            val result = snackbarHostState.showSnackbar(
                message = "Favorito eliminado",
                actionLabel = "Deshacer",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoRemove()
            } else {
                viewModel.dismissUndo()
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Favoritos") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (state.favorites.isEmpty()) {
            EmptyContent(
                message = "Todavía no guardaste ningún favorito.",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 8.dp
                )
            ) {
                items(state.favorites, key = { it.id }) { event ->
                    EventCard(
                        event = event,
                        isFavorite = event.id in favoriteIds,
                        onClick = { onEventClick(event.id) },
                        onFavoriteToggle = { viewModel.toggleFavorite(event) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
