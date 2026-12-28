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

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import net.opatry.resume.data.AppLanguageRepository
import net.opatry.resume.diagnostics.Analytics
import net.opatry.resume.diagnostics.AnalyticsEvent
import net.opatry.resume.model.AppLanguage

class AppLanguageViewModel(
    private val repository: AppLanguageRepository,
    private val analytics: Analytics,
) : ViewModel() {
    private val _language = MutableStateFlow(AppLanguage.FollowSystem)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    val isSupported: Boolean get() = repository.isSupported

    fun loadLanguage() {
        _language.value = repository.current()
    }

    fun selectLanguage(language: AppLanguage) {
        repository.select(language)
        _language.value = language
        analytics.track(AnalyticsEvent.LanguageSelect(language.analyticsLanguage()))
    }

    private fun AppLanguage.analyticsLanguage(): AnalyticsEvent.LanguageSelect.Language = when (this) {
        AppLanguage.FollowSystem -> AnalyticsEvent.LanguageSelect.Language.System
        AppLanguage.English -> AnalyticsEvent.LanguageSelect.Language.English
        AppLanguage.French -> AnalyticsEvent.LanguageSelect.Language.French
    }
}
