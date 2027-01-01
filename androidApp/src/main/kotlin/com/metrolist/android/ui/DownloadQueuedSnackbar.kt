package com.metrolist.android.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.components.images.AsyncImage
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
        events.tryEmit(DownloadQueuedSnackbarVisuals(title, thumbnail, message))
    }
}

@Composable
internal fun DownloadQueuedSnackbarPill(notification: DownloadQueuedSnackbarVisuals) {
    val artworkShape = RoundedCornerShape(10.dp)
    val fallbackPainter = rememberVectorPainter(MetrolistIcons.Outlined.Download)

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
            if (notification.thumbnail.isNullOrBlank()) {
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
                AsyncImage(
                    url = notification.thumbnail,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    shape = artworkShape,
                    error = fallbackPainter,
                    showPlaceholderBackground = false,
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
