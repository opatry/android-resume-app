package net.opatry.resume.di

import org.koin.dsl.module

val appModule = module {
    includes(diagnosticsModule, networkModule)
}
