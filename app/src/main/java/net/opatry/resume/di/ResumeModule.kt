/*
 Copyright 2024 Olivier Patry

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

package net.opatry.resume.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import net.opatry.json.resume.JsonResumeClient
import net.opatry.resume.R
import net.opatry.resume.data.EnglishNoticeRepository
import net.opatry.resume.data.OwnProjectUrl
import net.opatry.resume.data.ResumeCache
import net.opatry.resume.data.ResumeRepository
import net.opatry.resume.data.ResumeSourceUrl
import net.opatry.resume.presentation.resume.ResumeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.koin.plugin.module.dsl.create
import java.io.File

val resumeModule = module {
    single { create(::JsonResumeClient) }
    single { ResumeSourceUrl(androidContext().getString(R.string.resume_source_url)) }
    single { OwnProjectUrl(androidContext().getString(R.string.github_url)) }
    single { ResumeCache(File(androidContext().filesDir, RESUME_CACHE_FILE)) }
    single { create(::ResumeRepository) }
    single { EnglishNoticeRepository(store = androidContext().noticeStore, now = { System.currentTimeMillis() }) }
    viewModel { create(::ResumeViewModel) }
}

private const val RESUME_CACHE_FILE = "resume.json"

// A corrupt file reads as nothing saved: the notice shows once more, which is harmless next to a lost app start.
private val Context.noticeStore: DataStore<Preferences> by preferencesDataStore(
    name = "notices",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)
