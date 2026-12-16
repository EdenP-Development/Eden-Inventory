package com.edenpractical.inventory

import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable

/** Shared light-surface Eden Inventory visual tokens. No persistence or workflow dependencies. */
internal object InventoryVisuals {
    val background = 0xFFF7F7F2.toInt()
    val surface = 0xFFFFFFFF.toInt()
    val ink = 0xFF202826.toInt()
    val muted = 0xFF52645D.toInt()
    val primary = 0xFF24574B.toInt()
    val secondary = 0xFFE5ECE7.toInt()
    val outline = 0xFFD2DED5.toInt()
    val onPrimary = 0xFFFFFFFF.toInt()
    val warningInk = 0xFF80500B.toInt()
    val warningSurface = 0xFFFFEFD2.toInt()

    const val radiusDp = 12
    const val touchDp = 48

    fun shape(fill: Int, radiusPx: Float, strokePx: Int = 0, stroke: Int = outline): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = radiusPx
            if (strokePx > 0) setStroke(strokePx, stroke)
        }

    fun button(fill: Int, radiusPx: Float, dark: Boolean): RippleDrawable =
        RippleDrawable(
            ColorStateList.valueOf(if (dark) 0x33FFFFFF else 0x2224574B),
            shape(fill, radiusPx),
            shape(0xFFFFFFFF.toInt(), radiusPx)
        )
}
