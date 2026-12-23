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
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import net.opatry.resume.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageRepositoryTest {
    @Test
    fun `given the system keeps french for the app, when the language is read, then french is shown`() {
        // Given
        val repository = AppLanguageRepository(isSupported = true, readTags = { "fr" }, writeTags = {})

        // When
        val language = repository.current()

        // Then
        assertEquals(AppLanguage.French, language)
    }

    @Test
    fun `given english is picked, when the language is saved, then the system receives english`() {
        // Given
        val written = mutableListOf<String>()
        val repository = AppLanguageRepository(isSupported = true, readTags = { "" }, writeTags = { written += it })

        // When
        repository.select(AppLanguage.English)

        // Then
        assertEquals(listOf("en"), written)
    }

    @Test
    fun `given the system language is picked, when the language is saved, then the system receives no tag`() {
        // Given
        val written = mutableListOf<String>()
        val repository = AppLanguageRepository(isSupported = true, readTags = { "fr" }, writeTags = { written += it })

        // When
        repository.select(AppLanguage.FollowSystem)

        // Then
        assertEquals(listOf(""), written)
    }

    @Test
    fun `given android 12 or older, when the repository is built, then the choice is not supported`() {
        // Given
        val context = mockk<Context>(relaxed = true)

        // When
        val repository = appLanguageRepository(context, sdkInt = 32)

        // Then
        assertFalse(repository.isSupported)
        assertEquals(AppLanguage.FollowSystem, repository.current())
    }

    @Test
    fun `given android 13, when the language is picked, then the system manager receives french`() {
        // Given
        val manager = mockk<LocaleManager>(relaxed = true)
        val frenchOnly = mockk<LocaleList>()
        mockkStatic(LocaleList::class)
        every { LocaleList.forLanguageTags("fr") } returns frenchOnly
        val context = mockk<Context>()
        every { context.getSystemService(LocaleManager::class.java) } returns manager
        val repository = appLanguageRepository(context, sdkInt = 33)

        // When
        repository.select(AppLanguage.French)

        // Then
        assertTrue(repository.isSupported)
        verify { manager.applicationLocales = frenchOnly }
        unmockkStatic(LocaleList::class)
    }

    @Test
    fun `given android 13 with no app language, when the language is read, then the system language is followed`() {
        // Given
        val noAppLanguage = mockk<LocaleList>()
        every { noAppLanguage.toLanguageTags() } returns ""
        val manager = mockk<LocaleManager>()
        every { manager.applicationLocales } returns noAppLanguage
        val context = mockk<Context>()
        every { context.getSystemService(LocaleManager::class.java) } returns manager
        val repository = appLanguageRepository(context, sdkInt = 33)

        // When
        val language = repository.current()

        // Then
        assertEquals(AppLanguage.FollowSystem, language)
    }
}
