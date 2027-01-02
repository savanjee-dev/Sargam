package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.metrolist.shared.ui.components.images.AsyncImage

@Composable
fun LocalPlaylistArtwork(
    thumbnails: List<String>,
    modifier: Modifier = Modifier,
    fallbackUrl: String? = null,
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        if (thumbnails.isEmpty()) {
            SurSargamSeasonalLogo(Modifier.fillMaxSize(), fitDecorations = true)
        } else {
            val artwork = thumbnails.firstOrNull()?.takeIf(String::isNotBlank) ?: fallbackUrl
            if (artwork.isNullOrBlank()) {
                SurSargamSeasonalLogo(Modifier.fillMaxSize(), fitDecorations = true)
            } else {
                AsyncImage(
                    url = artwork,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
    }
}
