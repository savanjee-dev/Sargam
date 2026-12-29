/**
 * SurSargam Android application.
 * Licensed under GPL-3.0.
 */

package com.metrolist.android.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.DrawableRes
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.settings.AppIcon

private const val MANIFEST_PACKAGE = "com.metrolist.android"

/** Aliases older versions enabled. Keep them disabled without removing their manifest identities. */
private val RETIRED_ALIAS_NAMES = listOf("MainActivityDefault", "MainActivityDynamic", "MainActivityDynamicBg")

/** The manifest alias that shows this icon. Renaming one drops the launcher entry of everyone who selected it. */
private val AppIcon.aliasName: String
    get() =
        "MainActivity" +
            when (this) {
                AppIcon.STATIC -> "KayeStatic"
                else -> name.split('_').joinToString("") { it.lowercase().replaceFirstChar(Char::uppercaseChar) }
            }

object IconUtils {
    @Synchronized
    fun syncWithPreference(context: Context) {
        val savedPreference = Settings.shared.appIcon
        val preferred = AppIcon.fromPreference(savedPreference)
        // Normalize any previously selected hidden Palestine icon to the default launcher icon.
        if (savedPreference != preferred.name || !hasIcon(context, preferred)) {
            Settings.shared.appIcon = AppIcon.ORIGINAL.name
        }
        setIcon(context, preferred)
    }

    /** Returns false for seasonal/legacy aliases absent from this particular APK manifest. */
    fun hasIcon(context: Context, icon: AppIcon): Boolean =
        try {
            context.packageManager.getActivityInfo(icon.componentName(context), PackageManager.MATCH_DISABLED_COMPONENTS)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }

    @Synchronized
    fun setIcon(
        context: Context,
        icon: AppIcon,
    ) {
        val pm = context.packageManager
        // A stale preference or an alias omitted by a build must never crash app startup/settings.
        val selected = if (hasIcon(context, icon)) icon else AppIcon.ORIGINAL
        if (!hasIcon(context, selected)) return

        val changes =
            buildList {
                if (!pm.isEnabled(selected.componentName(context), enabledByDefault = selected == AppIcon.ORIGINAL)) {
                    add(selected.componentName(context) to PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
                }
                val others =
                    (AppIcon.entries.filter { hasIcon(context, it) } - selected)
                        .associate { it.componentName(context) to (it == AppIcon.ORIGINAL) } +
                        RETIRED_ALIAS_NAMES
                            .map { ComponentName(context, "$MANIFEST_PACKAGE.$it") }
                            .filter { component ->
                                try {
                                    pm.getActivityInfo(component, PackageManager.MATCH_DISABLED_COMPONENTS)
                                    true
                                } catch (_: PackageManager.NameNotFoundException) {
                                    false
                                }
                            }.associateWith { false }
                others.forEach { (component, enabledByDefault) ->
                    if (pm.isEnabled(component, enabledByDefault)) {
                        add(component to PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
                    }
                }
            }
        if (changes.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.setComponentEnabledSettings(
                changes.map { (component, state) ->
                    PackageManager.ComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
                },
            )
        } else {
            changes.forEach { (component, state) ->
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
    }

    /** Returns the requested icon, safely falling back when an old or seasonal alias is not in the manifest. */
    @DrawableRes
    fun iconResource(
        context: Context,
        icon: AppIcon,
    ): Int {
        val pm = context.packageManager
        return try {
            pm.getActivityInfo(icon.componentName(context), PackageManager.MATCH_DISABLED_COMPONENTS).iconResource
        } catch (_: PackageManager.NameNotFoundException) {
            try {
                pm.getActivityInfo(AppIcon.ORIGINAL.componentName(context), PackageManager.MATCH_DISABLED_COMPONENTS).iconResource
            } catch (_: PackageManager.NameNotFoundException) {
                context.applicationInfo.icon
            }
        }
    }

    private fun AppIcon.componentName(context: Context) = ComponentName(context, "$MANIFEST_PACKAGE.$aliasName")

    private fun PackageManager.isEnabled(
        component: ComponentName,
        enabledByDefault: Boolean,
    ): Boolean =
        when (getComponentEnabledSetting(component)) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> enabledByDefault
            else -> false
        }
}
