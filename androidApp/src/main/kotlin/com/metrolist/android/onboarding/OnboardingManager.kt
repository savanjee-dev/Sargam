package com.metrolist.android.onboarding

import android.content.Context
import androidx.core.content.edit

/**
 * Fresh SurSargam installs open directly to Home.
 * Legacy database migration remains available when an unsupported old library is detected.
 */
class OnboardingManager(
    context: Context,
    hasLegacyInstallation: Boolean,
) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    init {
        if (hasLegacyInstallation) preferences.edit { putBoolean(KEY_COMPLETE, false) }
    }

    val isComplete: Boolean
        get() = preferences.getBoolean(KEY_COMPLETE, true)

    fun complete() {
        preferences.edit { putBoolean(KEY_COMPLETE, true) }
    }

    companion object {
        // Keep the existing preference namespace so upgrades preserve prior migration state.
        private const val PREFERENCES_NAME = "metrolist_onboarding"
        private const val KEY_COMPLETE = "completed_v1"
    }
}
