package net.opatry.resume.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.CurlUserAgent
import org.koin.dsl.module
import org.koin.plugin.module.dsl.create

val networkModule = module {
    single<HttpClient> { create(::buildHttpClient) }
}

fun buildHttpClient(): HttpClient = HttpClient(CIO) {
    CurlUserAgent()
}
