package com.metrolist.android.utils

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.settings.AppIcon

fun showSurSargamToast(
    context: Context,
    message: String,
    duration: Int = Toast.LENGTH_SHORT,
) {
    val density = context.resources.displayMetrics.density
    val horizontalPadding = (18 * density).toInt()
    val verticalPadding = (12 * density).toInt()
    val iconSize = (24 * density).toInt()
    val selectedIcon = AppIcon.fromPreference(Settings.shared.appIcon)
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
        setImageDrawable(context.resources.getDrawable(IconUtils.iconResource(context, selectedIcon), context.theme))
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
        this.duration = duration
        view = container
        setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, (64 * density).toInt())
    }.show()
}
