package com.metrolist.android.onboarding

import android.content.Context

/**
 * SurSargam skips first-run onboarding so a fresh install opens directly to Home.
 * Runtime permissions are still requested by the individual features that need them.
 */
class OnboardingManager(
    @Suppress("UNUSED_PARAMETER") context: Context,
    @Suppress("UNUSED_PARAMETER") hasLegacyInstallation: Boolean,
) {
    val isComplete: Boolean
        get() = true

    fun complete() = Unit
}
