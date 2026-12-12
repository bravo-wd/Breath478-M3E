package com.m3e.breath478.util

import android.app.Activity
import android.os.Build
import android.view.Display
import android.view.WindowManager

object WindowPrefs {

    fun preferHighRefreshRate(activity: Activity) {
        val win = activity.window ?: return
        val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        }
        val lp = win.attributes
        if (display != null) {
            val cur = display.mode
            val best = display.supportedModes
                .filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }
                .maxByOrNull { it.refreshRate }
            if (best != null) {
                lp.preferredDisplayModeId = best.modeId
                lp.preferredRefreshRate = best.refreshRate
                win.attributes = lp
            }
        }
    }

    fun setDim(activity: Activity, dim: Boolean) {
        val win = activity.window ?: return
        val lp = win.attributes
        lp.screenBrightness = if (dim) 0.03f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        win.attributes = lp
    }
}
