package com.metrolist.android.ui.utils

import com.metrolist.android.playback.PlayerConnection
import com.metrolist.shared.model.SongItem
import kotlinx.coroutines.CoroutineScope

/**
 * Dispatches a song tap immediately. PlayerConnection owns service binding and
 * queues playback commands until the playback service is ready, so this call
 * must not be delayed in a screen-scoped coroutine that can be cancelled when
 * the UI changes.
 */
@Suppress("UNUSED_PARAMETER")
fun playSong(
    song: SongItem,
    playerConnection: PlayerConnection?,
    scope: CoroutineScope,
    songs: List<SongItem> = emptyList(),
    startVideo: Boolean = false,
) {
    val connection = playerConnection ?: return
    val index = songs.indexOfFirst { it === song }.takeIf { it >= 0 }
        ?: songs.indexOfFirst { it.id == song.id }

    if (index >= 0) {
        connection.playQueue(songs, startIndex = index, finite = true, startVideo = startVideo)
    } else {
        connection.playSong(song, "", startVideo = startVideo)
    }
}

fun playQueue(
    songs: List<SongItem>,
    index: Int,
    playerConnection: PlayerConnection?,
    queueTitle: String? = null,
    shuffleModeEnabled: Boolean? = null,
) {
    playerConnection?.playQueue(songs, index, queueTitle, shuffleModeEnabled = shuffleModeEnabled)
}
