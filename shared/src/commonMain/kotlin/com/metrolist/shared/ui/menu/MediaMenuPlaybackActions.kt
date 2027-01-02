package com.metrolist.shared.ui.menu

import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.playback.PlaybackSnackbarEvents
import com.metrolist.shared.playback.fromPlaylist
import com.metrolist.shared.ui.playback.PlaybackController
import kotlinx.coroutines.CancellationException

class MediaMenuPlaybackActions(
    private val item: YTItem,
    private val playback: PlaybackController,
    private val withSongs: ((List<SongItem>) -> Unit) -> Unit,
    private val resetArtistShuffle: Boolean = false,
) {
    private fun playableSongs(songs: List<SongItem>) = songs.filterNot { it.isUnavailable }.fromPlaylist((item as? PlaylistItem)?.id)

    fun play() = withSongs { songs ->
        playableSongs(songs).takeIf { it.isNotEmpty() }?.let {
            // Starting playback is intentionally silent; confirmations are reserved for queue actions.
            play(it, shuffle = false)
        }
    }

    fun shuffle() = withSongs { songs ->
        playableSongs(songs).takeIf { it.isNotEmpty() }?.let {
            // Shuffle starts playback and should not show a toast.
            play(it, shuffle = true)
        }
    }

    // Podcast episodes load newest first.
    fun playOldestFirst() = withSongs { songs ->
        playableSongs(songs).asReversed().takeIf { it.isNotEmpty() }?.let {
            play(it, shuffle = false)
            PlaybackSnackbarEvents.emit("Playing oldest episodes first")
        }
    }

    fun playNext() = withSongs { songs ->
        playableSongs(songs).takeIf { it.isNotEmpty() }?.let {
            playback.playNext(it)
            PlaybackSnackbarEvents.emit("Added to play next")
        }
    }

    fun addToQueue() = withSongs { songs ->
        playableSongs(songs).takeIf { it.isNotEmpty() }?.let {
            playback.addToQueue(it)
            PlaybackSnackbarEvents.emit("Added to queue")
        }
    }

    private fun play(
        songs: List<SongItem>,
        shuffle: Boolean,
    ) {
        if (songs.isEmpty()) return
        val songsOnly = item is ArtistItem
        if (!shuffle && songsOnly && resetArtistShuffle && playback.state.value.isShuffled) playback.toggleShuffle()
        if (shuffle) {
            playback.shuffleQueue(songs, songsOnly = songsOnly)
        } else if (item is AlbumItem) {
            playback.playQueue(songs)
        } else {
            playback.play(songs.first(), songs, songsOnly = songsOnly)
        }
    }
}

internal suspend fun withMediaMenuSongs(
    resolveSongs: suspend () -> List<SongItem>,
    action: (List<SongItem>) -> Unit,
) {
    val songs =
        try {
            resolveSongs()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            return
        }
    if (songs.isNotEmpty()) action(songs)
}
