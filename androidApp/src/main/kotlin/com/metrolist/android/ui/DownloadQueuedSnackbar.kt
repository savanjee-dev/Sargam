package com.metrolist.android.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.compose.rememberConstraintsSizeResolver
import coil3.request.ImageRequest
import androidx.compose.runtime.collectAsState
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow

internal data class DownloadQueuedSnackbarVisuals(
    val title: String,
    val thumbnail: String?,
    override val message: String,
) : SnackbarVisuals {
    override val actionLabel: String? = null
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Short
}

internal object DownloadQueuedNotifications {
    val events = MutableSharedFlow<DownloadQueuedSnackbarVisuals>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    fun show(title: String, thumbnail: String?, message: String) {
        events.tryEmit(DownloadQueuedSnackbarVisuals(title, thumbnail?.trim()?.takeIf(String::isNotEmpty), message))
    }
}

@Composable
internal fun DownloadQueuedSnackbarPill(notification: DownloadQueuedSnackbarVisuals) {
    val context = LocalContext.current
    val artworkShape = RoundedCornerShape(10.dp)
    val fallbackPainter = rememberVectorPainter(MetrolistIcons.Outlined.Download)
    val sizeResolver = rememberConstraintsSizeResolver()
    val artworkRequest = remember(context, notification.thumbnail, sizeResolver) {
        ImageRequest.Builder(context)
            .data(notification.thumbnail)
            .size(sizeResolver)
            .build()
    }
    val artworkPainter = rememberAsyncImagePainter(model = artworkRequest)
    val artworkState by artworkPainter.state.collectAsState()
    val showArtwork = artworkState is AsyncImagePainter.State.Success

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (notification.thumbnail.isNullOrBlank() || artworkState is AsyncImagePainter.State.Error) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = artworkShape,
                    color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.12f),
                ) {
                    Icon(
                        painter = fallbackPainter,
                        contentDescription = null,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            } else {
                Image(
                    painter = artworkPainter,
                    contentDescription = if (showArtwork) "Download artwork" else null,
                    modifier = Modifier.size(36.dp).then(sizeResolver).clip(artworkShape),
                    contentScale = ContentScale.Crop,
                )
            }
            Column(modifier = Modifier.padding(start = 10.dp)) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
