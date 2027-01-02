package com.metrolist.android.ui

import android.graphics.drawable.GradientDrawable
import android.os.SystemClock
import android.util.TypedValue
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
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
        val density = resources.displayMetrics.density
        val horizontalPadding = (18 * density).toInt()
        val verticalPadding = (12 * density).toInt()
        val iconSize = (24 * density).toInt()
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding)
            setBackground(GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(0xE633241D.toInt())
                cornerRadius = 28 * density
            })
            elevation = 8 * density
        }
        val iconView = ImageView(context).apply {
            setImageDrawable(resources.getDrawable(IconUtils.iconResource(context, selectedIcon), context.theme))
            layoutParams = LinearLayout.LayoutParams(iconSize, iconSize).apply {
                marginEnd = (10 * density).toInt()
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Selected SurSargam app icon"
        }
        val messageView = TextView(context).apply {
            text = message
            setTextColor(android.graphics.Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            maxLines = 2
        }
        container.addView(iconView)
        container.addView(messageView)
        Toast(context).apply {
            duration = Toast.LENGTH_SHORT
            view = container
            setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, (64 * density).toInt())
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
