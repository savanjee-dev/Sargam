package com.metrolist.shared.playback

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.jetbrains.compose.resources.StringResource

/**
 * Buffered one-shot notifications for playback actions.
 *
 * A channel keeps a confirmation queued if the app's snackbar collector is briefly
 * between compositions, rather than silently dropping it as a no-replay SharedFlow can.
 */
object PlaybackSnackbarEvents {
    private val messageQueue = Channel<String>(Channel.BUFFERED)
    val messages = messageQueue.receiveAsFlow()

    private val resourceMessageQueue = Channel<StringResource>(Channel.BUFFERED)
    val resourceMessages = resourceMessageQueue.receiveAsFlow()

    fun emit(message: String) {
        messageQueue.trySend(message)
    }

    fun emit(resource: StringResource) {
        resourceMessageQueue.trySend(resource)
    }
}
