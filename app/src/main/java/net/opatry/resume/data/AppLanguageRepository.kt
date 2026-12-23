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

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList
import androidx.annotation.RequiresApi
import net.opatry.resume.model.AppLanguage

/**
 * Reads and writes the per-app language. The system only keeps one before Android 13, so there is nothing to offer
 * below it: [isSupported] is false and the choice is left out of the app.
 */
class AppLanguageRepository(
    val isSupported: Boolean,
    private val readTags: () -> String,
    private val writeTags: (String) -> Unit,
) {
    fun current(): AppLanguage = AppLanguage.fromLanguageTags(readTags())

    fun select(language: AppLanguage) {
        writeTags(language.tag.orEmpty())
    }
}

/** Repository for this device, or the unsupported one below Android 13. */
fun appLanguageRepository(context: Context, sdkInt: Int): AppLanguageRepository = if (sdkInt >= 33) {
    systemLanguageRepository(context)
} else {
    AppLanguageRepository(isSupported = false, readTags = { "" }, writeTags = {})
}

@RequiresApi(33)
private fun systemLanguageRepository(context: Context): AppLanguageRepository {
    val manager = context.getSystemService(LocaleManager::class.java)
    return AppLanguageRepository(
        isSupported = true,
        readTags = { manager.applicationLocales.toLanguageTags() },
        writeTags = { tags -> manager.applicationLocales = LocaleList.forLanguageTags(tags) },
    )
}
