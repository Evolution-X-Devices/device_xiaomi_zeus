/*
 * SPDX-FileCopyrightText: 2026 Ahmet033
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeus.parts

import android.content.Context
import android.os.Parcel
import android.os.RemoteException
import android.os.ServiceManager
import android.util.Log

/** Screen saturation through SurfaceFlinger, in percent (100 = original). */
object ScreenSaturation {
    private const val TAG = "ZeusSaturation"
    private const val PREFS = "display_tuning"
    private const val KEY = "screen_saturation_percent"
    const val MIN = 100
    const val MAX = 200
    const val DEFAULT = 100

    private const val SURFACE_COMPOSER_INTERFACE = "android.ui.ISurfaceComposer"
    private const val TRANSACTION_SATURATION = 1022

    private fun prefs(context: Context) =
        context.createDeviceProtectedStorageContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun get(context: Context): Int = clamp(prefs(context).getInt(KEY, DEFAULT))

    fun set(context: Context, percent: Int) {
        prefs(context).edit().putInt(KEY, clamp(percent)).apply()
        apply(percent)
    }

    fun restore(context: Context) {
        val percent = get(context)
        // 100% is what SurfaceFlinger starts with, nothing to do
        if (percent != DEFAULT) apply(percent)
    }

    /** Re-applies even the default value, e.g. after a color mode change. */
    fun reapply(context: Context) = apply(get(context))

    private fun apply(percent: Int) {
        val flinger = ServiceManager.getService("SurfaceFlinger") ?: return
        val data = Parcel.obtain()
        try {
            data.writeInterfaceToken(SURFACE_COMPOSER_INTERFACE)
            data.writeFloat(clamp(percent) / 100f)
            flinger.transact(TRANSACTION_SATURATION, data, null, 0)
        } catch (e: RemoteException) {
            Log.e(TAG, "Failed to apply saturation", e)
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to apply saturation", e)
        } finally {
            data.recycle()
        }
    }

    private fun clamp(percent: Int) = percent.coerceIn(MIN, MAX)
}
