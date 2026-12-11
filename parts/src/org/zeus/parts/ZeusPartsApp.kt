/*
 * SPDX-FileCopyrightText: 2026 Ahmet033
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeus.parts

import android.app.Application

class ZeusPartsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DisplayResolution.applyDefaultOnce(this)
    }
}
