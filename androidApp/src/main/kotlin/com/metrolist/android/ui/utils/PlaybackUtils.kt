package com.metrolist.android.ui.utils

import com.metrolist.android.playback.PlayerConnection
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.youtube.playback.PlaybackEventKind
import com.metrolist.shared.youtube.playback.PlaybackEventLog
import kotlinx.coroutines.CoroutineScope

@Suppress("UNUSED_PARAMETER")
fun playSong(
    song: SongItem,
    playerConnection: PlayerConnection?,
    scope: CoroutineScope,
    songs: List<SongItem> = emptyList(),
    startVideo: Boolean = false,
) {
    val index = songs.indexOfFirst { it === song }.takeIf { it >= 0 }
        ?: songs.indexOfFirst { it.id == song.id }
    PlaybackEventLog.info(
        PlaybackEventKind.PLAYER,
        "Song tap reached playback dispatcher.",
        videoId = song.id,
        details = mapOf(
            "playerConnectionAvailable" to (playerConnection != null).toString(),
            "queueSize" to songs.size.toString(),
            "selectedIndex" to index.toString(),
            "startVideo" to startVideo.toString(),
        ),
    )
    val connection = playerConnection ?: return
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
