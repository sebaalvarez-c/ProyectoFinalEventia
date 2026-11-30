package com.example.proyecto_final_eventia.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.proyecto_final_eventia.domain.model.Venue

// Carga la imagen remota del lugar y presenta un marcador como respaldo.
@Composable
fun VenueImage(
    venue: Venue,
    modifier: Modifier = Modifier,
    shape: Shape,
    contentScale: ContentScale = ContentScale.Crop
) {
    val imageUrl = venue.imageUrl?.takeIf(String::isNotBlank)
    if (imageUrl == null) {
        VenueImagePlaceholder(modifier, shape)
    } else {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = venue.name,
            contentScale = contentScale,
            modifier = modifier.clip(shape),
            loading = { VenueImagePlaceholder(Modifier.fillMaxSize(), shape) },
            error = { VenueImagePlaceholder(Modifier.fillMaxSize(), shape) },
            success = { SubcomposeAsyncImageContent() }
        )
    }
}

@Composable
private fun VenueImagePlaceholder(modifier: Modifier, shape: Shape) {
    Box(
        modifier = modifier.clip(shape).background(MaterialTheme.colorScheme.tertiaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Place,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}
