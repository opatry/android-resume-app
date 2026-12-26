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

package net.opatry.resume.di

import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import net.opatry.resume.data.AppUpdateTrace
import net.opatry.resume.data.AppUpdates
import net.opatry.resume.data.PlayAppUpdates
import net.opatry.resume.data.TracedAppUpdateManager
import net.opatry.resume.presentation.update.AppUpdateController
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import java.time.LocalTime
import java.time.temporal.ChronoUnit

val updateModule = module {
    single { AppUpdateTrace(now = { LocalTime.now().truncatedTo(ChronoUnit.SECONDS).toString() }) }
    single<AppUpdateManager> { TracedAppUpdateManager(AppUpdateManagerFactory.create(androidContext()), trace = get()) }
    single<AppUpdates> { PlayAppUpdates(manager = get(), logger = get()) }
    single { AppUpdateController(updates = get(), logger = get()) }
}
