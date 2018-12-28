/*
 Copyright 2018 Olivier Patry

 Permission is hereby granted, free of charge, to any person obtaining
 a copy of this software and associated documentation files (the "Software"),
 to deal in the Software without restriction, including without limitation
 the rights to use, copy, modify, merge, publish, distribute, sublicense,
 and/or sell copies of the Software, and to permit persons to whom the Software
 is furnished to do so, subject to the following conditions:

 The above copyright notice and this permission notice shall be included in
 all copies or substantial portions of the Software.

 THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY
 CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT,
 TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE
 OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package net.opatry.resume

import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.lifecycle.MutableLiveData

class AppsPrefsRepository(override val prefs: SharedPreferences)
    : PrefsRepository(prefs, "app") {

    val nightMode = MutableLiveData<Boolean>()

    init {
        bind()

        applyNightMode()
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        when (key) {
            getKey(NIGHT_MODE_KEY) -> applyNightMode()
        }
    }

    private fun applyNightMode() {
        val nightModeValue = prefs.getBoolean(getKey(NIGHT_MODE_KEY), DEFAULT_NIGHT_MODE == AppCompatDelegate.MODE_NIGHT_YES)
        AppCompatDelegate.setDefaultNightMode(if (nightModeValue) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
        nightMode.value = nightModeValue
    }

    fun toggleNightMode() {
        prefs.edit {
            putBoolean(getKey(NIGHT_MODE_KEY), nightMode.value != true)
        }
    }

    companion object {
        const val NIGHT_MODE_KEY = "night_mode"
        const val DEFAULT_NIGHT_MODE = AppCompatDelegate.MODE_NIGHT_NO
    }
}
