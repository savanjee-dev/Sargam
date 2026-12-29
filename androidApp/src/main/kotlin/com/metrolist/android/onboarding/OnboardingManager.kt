package com.metrolist.android.onboarding

import android.content.Context

/**
 * Onboarding is intentionally skipped in SurSargam: a fresh install opens directly to Home.
 * Runtime permissions continue to be requested by the feature that needs them.
 */
class OnboardingManager(
    context: Context,
    @Suppress("UNUSED_PARAMETER") hasLegacyInstallation: Boolean,
) {
    @Suppress("UNUSED_PARAMETER")
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    val isComplete: Boolean
        get() = true

    fun complete() = Unit

    companion object {
        private const val PREFERENCES_NAME = "sursargam_onboarding"
    }
}
