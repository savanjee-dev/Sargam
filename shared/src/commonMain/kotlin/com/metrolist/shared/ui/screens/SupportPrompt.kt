/**
 * SurSargam Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.PopupVisibility
import kotlinx.datetime.Clock
import kotlin.random.Random

private const val SupportPromptIntervalMillis = 7L * 24L * 60L * 60L * 1000L
private val SupportPromptLaunchRange = 8..20
private const val SurSargamUpiUri =
    "upi://pay?pa=savansingh@kotakbank&pn=Savan%20Jee&cu=INR&tn=Support%20SurSargam"

internal object SupportPromptSchedule {
    private var dueThisLaunch: Boolean? = null

    /** Counts one eligible app launch and reports whether the prompt is due. */
    fun claimLaunch(
        settings: Settings = Settings.shared,
        nowMillis: Long = Clock.System.now().toEpochMilliseconds(),
    ): Boolean =
        !settings.supportPromptDismissed &&
            (dueThisLaunch ?: isDue(settings, nowMillis).also { dueThisLaunch = it })

    fun dismissForLaunch() {
        dueThisLaunch = false
    }

    internal fun isDue(
        settings: Settings,
        nowMillis: Long = Clock.System.now().toEpochMilliseconds(),
        random: Random = Random.Default,
    ): Boolean {
        if (settings.supportPromptDismissed) return false

        val lastShownAt = settings.supportPromptLastShownAtEpochMillis
        if (lastShownAt > 0L) {
            if (nowMillis - lastShownAt < SupportPromptIntervalMillis) return false
            settings.supportPromptLastShownAtEpochMillis = nowMillis
            return true
        }

        // Preserve the original first-time prompt cadence for existing installations.
        if (settings.supportPromptLaunchThreshold !in SupportPromptLaunchRange) {
            settings.supportPromptLaunchThreshold = SupportPromptLaunchRange.random(random)
        }
        val launches = settings.supportPromptLaunches + 1
        if (launches < settings.supportPromptLaunchThreshold) {
            settings.supportPromptLaunches = launches
            return false
        }

        settings.supportPromptLaunches = 0
        settings.supportPromptLaunchThreshold = 0
        settings.supportPromptLastShownAtEpochMillis = nowMillis
        return true
    }
}

/** Shows the native SurSargam support prompt on Home, no more than once every seven days. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SupportPrompt(isEligible: Boolean) {
    var visible by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(isEligible) {
        if (isEligible) {
            if (!visible) visible = SupportPromptSchedule.claimLaunch()
        } else if (visible) {
            // If Home is left or playback starts, dismiss instead of resurfacing over the session.
            SupportPromptSchedule.dismissForLaunch()
            visible = false
        }
    }

    fun dismiss() {
        SupportPromptSchedule.dismissForLaunch()
        visible = false
    }

    PopupVisibility(visible = visible && isEligible) {
        AlertDialog(
            onDismissRequest = ::dismiss,
            icon = {
                Text(
                    text = "♥",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            },
            title = { Text("Enjoying SurSargam?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("If you're enjoying the app, consider supporting its development. Every contribution helps keep SurSargam growing.")
                    TextButton(
                        onClick = {
                            Settings.shared.supportPromptDismissed = true
                            dismiss()
                        },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text("Never show again")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = ::dismiss, shapes = ButtonDefaults.shapes()) {
                    Text("Maybe later")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        runCatching { uriHandler.openUri(SurSargamUpiUri) }
                        dismiss()
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("♥", fontWeight = FontWeight.Bold)
                        Text("Donate")
                    }
                }
            },
        )
    }
}
