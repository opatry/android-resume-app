/*
 Copyright 2026 Olivier Patry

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

package net.opatry.resume.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.first

/**
 * Keeps whether the English notice was shown. It stores the moment it was shown, not a flag, so that a date-based
 * rule can replace [isDue] later without changing what is saved.
 */
class EnglishNoticeRepository(
    private val store: DataStore<Preferences>,
    private val now: () -> Long,
) {
    /** The moment the notice was shown, or null while it never was. */
    suspend fun shownAt(): Long? = store.data.first()[ShownAtKey]

    /** Shown once: due while nothing was saved. A date-based rule would compare [shownAt] with the current time. */
    suspend fun isDue(): Boolean = shownAt() == null

    suspend fun markShown() {
        val at = now()
        store.edit { it[ShownAtKey] = at }
    }

    private companion object {
        val ShownAtKey = longPreferencesKey("english_notice_shown_at")
    }
}
