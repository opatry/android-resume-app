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

package net.opatry.resume.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {
    @Test
    fun `given no language tag, when read, then the system language is followed`() {
        // Given
        val tags = ""

        // When
        val language = AppLanguage.fromLanguageTags(tags)

        // Then
        assertEquals(AppLanguage.FollowSystem, language)
    }

    @Test
    fun `given a regional french tag, when read, then french is picked`() {
        // Given
        val tags = "fr-FR"

        // When
        val language = AppLanguage.fromLanguageTags(tags)

        // Then
        assertEquals(AppLanguage.French, language)
    }

    @Test
    fun `given english first in a list, when read, then english is picked`() {
        // Given
        val tags = "en-US,fr"

        // When
        val language = AppLanguage.fromLanguageTags(tags)

        // Then
        assertEquals(AppLanguage.English, language)
    }

    @Test
    fun `given a language the app is not written in, when read, then the system language is followed`() {
        // Given
        val tags = "de-DE"

        // When
        val language = AppLanguage.fromLanguageTags(tags)

        // Then
        assertEquals(AppLanguage.FollowSystem, language)
    }

    @Test
    fun `given a language, when its tag is read, then the tag is the one the system expects`() {
        // Given
        val language = AppLanguage.French

        // When
        val tag = language.tag

        // Then
        assertEquals("fr", tag)
    }
}
