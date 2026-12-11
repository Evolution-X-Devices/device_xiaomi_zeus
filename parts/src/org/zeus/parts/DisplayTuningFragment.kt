/*
 * SPDX-FileCopyrightText: 2026 Ahmet033
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeus.parts

import android.os.Bundle
import androidx.preference.ListPreference
import androidx.preference.Preference
import com.android.settingslib.widget.SettingsBasePreferenceFragment

class DisplayTuningFragment :
    SettingsBasePreferenceFragment(), Preference.OnPreferenceChangeListener {

    private val resolution by lazy { findPreference<ListPreference>(KEY_RESOLUTION)!! }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.display_tuning, rootKey)

        if (DisplayResolution.isSupported()) {
            resolution.entries = arrayOf(
                getString(R.string.display_resolution_fhd),
                getString(R.string.display_resolution_wqhd))
            resolution.entryValues = arrayOf(
                DisplayResolution.FHD_WIDTH.toString(),
                DisplayResolution.WQHD_WIDTH.toString())
            resolution.onPreferenceChangeListener = this
        } else {
            resolution.isVisible = false
            findPreference<Preference>(KEY_FOOTER)?.isVisible = false
        }
    }

    override fun onResume() {
        super.onResume()
        updateResolution()
    }

    override fun onPreferenceChange(preference: Preference, newValue: Any?): Boolean {
        when (preference) {
            resolution -> {
                val width = (newValue as String).toInt()
                Thread { DisplayResolution.apply(width) }.start()
                resolution.value = newValue
                resolution.summary = resolution.entry
            }
        }
        return true
    }

    private fun updateResolution() {
        if (!resolution.isVisible) return
        val width = DisplayResolution.currentWidth() ?: return
        resolution.value = width.toString()
        resolution.summary = resolution.entry
    }

    companion object {
        private const val KEY_RESOLUTION = "display_resolution"
        private const val KEY_FOOTER = "display_resolution_footer"
    }
}
