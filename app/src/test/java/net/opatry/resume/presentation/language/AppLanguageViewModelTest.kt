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

package net.opatry.resume.presentation.language

import net.opatry.resume.data.AppLanguageRepository
import net.opatry.resume.diagnostics.AnalyticsEvent
import net.opatry.resume.model.AppLanguage
import net.opatry.resume.testing.RecordingAnalytics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AppLanguageViewModelTest {
    private val analytics = RecordingAnalytics()

    @Test
    fun `given the app keeps english, when the language is loaded, then english is shown`() {
        // Given
        val repository = AppLanguageRepository(isSupported = true, readTags = { "en" }, writeTags = {})
        val viewModel = AppLanguageViewModel(repository, analytics)

        // When
        viewModel.loadLanguage()

        // Then
        assertEquals(AppLanguage.English, viewModel.language.value)
    }

    @Test
    fun `given french is picked, when the choice is made, then the system is told and french is shown`() {
        // Given
        val written = mutableListOf<String>()
        val repository = AppLanguageRepository(isSupported = true, readTags = { "" }, writeTags = { written += it })
        val viewModel = AppLanguageViewModel(repository, analytics)

        // When
        viewModel.selectLanguage(AppLanguage.French)

        // Then
        assertEquals(listOf("fr"), written)
        assertEquals(AppLanguage.French, viewModel.language.value)
    }

    @Test
    fun `given the device cannot keep a language, when the screen asks, then the choice is not offered`() {
        // Given
        val repository = AppLanguageRepository(isSupported = false, readTags = { "" }, writeTags = {})
        val viewModel = AppLanguageViewModel(repository, analytics)

        // Then
        assertFalse(viewModel.isSupported)
    }

    @Test
    fun `given a language chosen in about, when it is selected, then the choice is measured`() {
        // Given
        val repository = AppLanguageRepository(isSupported = true, readTags = { "en" }, writeTags = {})
        val viewModel = AppLanguageViewModel(repository, analytics)

        // When
        viewModel.selectLanguage(AppLanguage.French)

        // Then
        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.LanguageSelect(AnalyticsEvent.LanguageSelect.Language.French)), analytics.events)
    }

    @Test
    fun `given the language follows the system, when it is selected, then system is measured`() {
        // Given
        val repository = AppLanguageRepository(isSupported = true, readTags = { "en" }, writeTags = {})
        val viewModel = AppLanguageViewModel(repository, analytics)

        // When
        viewModel.selectLanguage(AppLanguage.FollowSystem)

        // Then
        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.LanguageSelect(AnalyticsEvent.LanguageSelect.Language.System)), analytics.events)
    }

    @Test
    fun `given the language is english, when it is selected, then english is measured`() {
        // Given
        val repository = AppLanguageRepository(isSupported = true, readTags = { "en" }, writeTags = {})
        val viewModel = AppLanguageViewModel(repository, analytics)

        // When
        viewModel.selectLanguage(AppLanguage.English)

        // Then
        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.LanguageSelect(AnalyticsEvent.LanguageSelect.Language.English)), analytics.events)
    }
}
