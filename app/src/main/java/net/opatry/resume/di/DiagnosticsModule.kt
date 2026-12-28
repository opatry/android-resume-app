package net.opatry.resume.di

import net.opatry.resume.diagnostics.Analytics
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.diagnostics.buildAnalytics
import net.opatry.resume.diagnostics.buildAppLogger
import org.koin.dsl.module
import org.koin.plugin.module.dsl.create

// The build variant picks the implementation: Logcat in debug, Crashlytics in release.
val diagnosticsModule = module {
    single<AppLogger> { create(::buildAppLogger) }
    single<Analytics> { create(::buildAnalytics) }
}
