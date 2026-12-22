plugins {
    alias(libs.plugins.jetbrains.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    testImplementation(libs.junit)

    implementation(libs.kotlinx.coroutines.core)

    implementation(libs.gson)

    implementation(projects.kravatar)
}
