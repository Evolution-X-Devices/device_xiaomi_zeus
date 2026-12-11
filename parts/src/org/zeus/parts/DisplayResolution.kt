/*
 * SPDX-FileCopyrightText: 2026 Ahmet033
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeus.parts

import android.app.ActivityManager
import android.content.Context
import android.graphics.Point
import android.os.RemoteException
import android.util.Log
import android.view.Display
import android.view.WindowManagerGlobal
import kotlin.math.roundToInt

/** FHD+ / WQHD+ switch on the 1440x3200 panel, done like `wm size` + `wm density`. */
object DisplayResolution {
    private const val TAG = "ZeusResolution"
    private const val PREFS = "display_tuning"
    private const val KEY_DEFAULT_APPLIED = "default_resolution_applied"
    const val FHD_WIDTH = 1080
    const val WQHD_WIDTH = 1440

    private val wm = WindowManagerGlobal.getWindowManagerService()

    fun isSupported(): Boolean = initialSize()?.x == WQHD_WIDTH

    fun currentWidth(): Int? = baseSize()?.x

    /** First boot only: start in FHD+, the user can switch to WQHD+ later. */
    fun applyDefaultOnce(context: Context) {
        val prefs = context.createDeviceProtectedStorageContext()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_DEFAULT_APPLIED, false)) return
        if (isSupported()) {
            Log.i(TAG, "First boot, switching to FHD+")
            apply(FHD_WIDTH)
        }
        prefs.edit().putBoolean(KEY_DEFAULT_APPLIED, true).commit()
    }

    fun apply(width: Int) {
        val initial = initialSize() ?: return
        val current = baseSize() ?: return
        if (current.x == width || wm == null) return
        try {
            val userId = ActivityManager.getCurrentUser()
            // Scale the density so the user's display size choice is kept
            val density =
                (wm.getBaseDisplayDensity(Display.DEFAULT_DISPLAY) * width.toFloat() / current.x)
                    .roundToInt()
            if (width == initial.x) {
                wm.clearForcedDisplaySize(Display.DEFAULT_DISPLAY)
            } else {
                wm.setForcedDisplaySize(Display.DEFAULT_DISPLAY, width, heightFor(initial, width))
            }
            if (width == initial.x &&
                density == wm.getInitialDisplayDensity(Display.DEFAULT_DISPLAY)) {
                wm.clearForcedDisplayDensityForUser(Display.DEFAULT_DISPLAY, userId)
            } else {
                wm.setForcedDisplayDensityForUser(Display.DEFAULT_DISPLAY, density, userId)
            }
        } catch (e: RemoteException) {
            Log.e(TAG, "Failed to change resolution", e)
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to change resolution", e)
        }
    }

    private fun heightFor(size: Point, width: Int) = (size.y * width.toFloat() / size.x).roundToInt()

    private fun initialSize(): Point? = try {
        Point().also { wm?.getInitialDisplaySize(Display.DEFAULT_DISPLAY, it) ?: return null }
    } catch (e: RemoteException) {
        null
    }

    private fun baseSize(): Point? = try {
        Point().also { wm?.getBaseDisplaySize(Display.DEFAULT_DISPLAY, it) ?: return null }
    } catch (e: RemoteException) {
        null
    }
}
