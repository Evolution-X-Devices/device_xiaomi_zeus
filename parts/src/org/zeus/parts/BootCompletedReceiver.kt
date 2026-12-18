/*
 * SPDX-FileCopyrightText: 2026 Ahmet033
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeus.parts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.provider.Settings
import android.util.Log
import android.view.Display
import kotlin.math.roundToInt

/**
 * The panel shows a thin flickering line when it drops to its 24 Hz mode, while 30 Hz and
 * above are clean. Start new installs with a 30 Hz minimum refresh rate; a value the user
 * has already picked is never touched.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val cr = context.contentResolver
        if (Settings.System.getString(cr, Settings.System.MIN_REFRESH_RATE) != null) return
        val display = context.getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY) ?: return
        if (display.supportedModes.none { it.refreshRate.roundToInt() == DEFAULT_MIN_REFRESH_RATE }) {
            return
        }
        Settings.System.putFloat(cr, Settings.System.MIN_REFRESH_RATE,
            DEFAULT_MIN_REFRESH_RATE.toFloat())
        Log.i(TAG, "Minimum refresh rate set to $DEFAULT_MIN_REFRESH_RATE Hz")
    }

    private companion object {
        const val TAG = "ZeusRefreshRate"
        const val DEFAULT_MIN_REFRESH_RATE = 30
    }
}
