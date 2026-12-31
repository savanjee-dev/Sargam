package com.metrolist.android.ui

import android.os.SystemClock
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ImageSpan
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.back_again_to_exit
import com.metrolist.android.utils.IconUtils
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.settings.AppIcon
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RootExitBackHandler(
    enabled: Boolean,
    onExit: () -> Unit,
) {
    val confirmation = remember(enabled) { BackExitConfirmation() }
    val context = LocalContext.current
    val resources = LocalResources.current
    val message = stringResource(Res.string.back_again_to_exit)
    val selectedIcon = AppIcon.fromPreference(Settings.shared.appIcon)
    val toast = remember(context, message, confirmation, selectedIcon) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).apply {
            val icon = resources.getDrawable(IconUtils.iconResource(context, selectedIcon), context.theme)
            val iconSize = (24 * resources.displayMetrics.density).toInt()
            icon?.setBounds(0, 0, iconSize, iconSize)
            val content = SpannableString("  $message")
            if (icon != null) {
                content.setSpan(ImageSpan(icon, ImageSpan.ALIGN_CENTER), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            setText(content)
        }
    }
    LifecycleResumeEffect(confirmation, toast) {
        onPauseOrDispose {
            confirmation.reset()
            toast.cancel()
        }
    }
    NavigationBackHandler(enabled = enabled) {
        if (confirmation.onBack(SystemClock.uptimeMillis())) {
            toast.cancel()
            onExit()
        } else {
            toast.show()
        }
    }
}

internal class BackExitConfirmation {
    private var lastBackMillis: Long? = null

    fun onBack(nowMillis: Long): Boolean {
        val previous = lastBackMillis
        if (previous != null && nowMillis - previous in 0L until 2_000L) {
            reset()
            return true
        }
        lastBackMillis = nowMillis
        return false
    }

    fun reset() {
        lastBackMillis = null
    }
}
