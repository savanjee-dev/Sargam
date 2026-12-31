package com.metrolist.android

import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalStartupPresentation = staticCompositionLocalOf<StartupPresentation?> { null }

internal class StartupPresentation {
    var contentLaidOut = false
    var homeRequired = false
    var homeLaidOut = false
    var homeCacheReady = false
    var avatarReady = true

    fun keepSplash(
        recovering: Boolean,
        restoringBackup: Boolean,
    ): Boolean {
        if (recovering || restoringBackup) return false
        // Use Android's normal first-frame handoff; do not hold the native splash
        // for an additional app-readiness condition before showing the custom splash.
        return !contentLaidOut
    }
}
