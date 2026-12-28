import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import com.mikepenz.aboutlibraries.plugin.DuplicateMode
import com.mikepenz.aboutlibraries.plugin.DuplicateRule
import com.mikepenz.aboutlibraries.plugin.StrictMode
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.compose.compiler)
    alias(libs.plugins.jetbrains.kotlin.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.koin.compiler.plugin)
    alias(libs.plugins.about.libraries)
}

// Play Store needs versionCode to climb on every upload. The publish workflow computes it from its run
// counter and hands it over via ci.version.code; off-CI builds stay at the minimum 1, so a stray
// dev-machine bundle cannot duplicate or regress a published code.
// Only published builds, the ones carrying that code, report to Crashlytics.
val isPublishedBuild = findProperty("ci.version.code") != null
val versionCodeValue = ((findProperty("ci.version.code") as? String)?.toIntOrNull() ?: 1).coerceAtLeast(1)

// The store screenshots show the initials of other companies instead of their logos: -Pstore.screenshots=true.
val storeScreenshots = (findProperty("store.screenshots") as? String).toBoolean()

android {
    namespace = "net.opatry.resume"
    compileSdk = libs.versions.compileSdk.get().toInt()
    compileSdkMinor = libs.versions.compileSdkMinor.get().toInt()

    defaultConfig {
        applicationId = "net.opatry.resume"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = versionCodeValue
        versionName = libs.versions.app.get()
        manifestPlaceholders["crashlyticsCollectionEnabled"] = isPublishedBuild
        manifestPlaceholders["analyticsCollectionEnabled"] = isPublishedBuild
        buildConfigField("boolean", "SHOW_THIRD_PARTY_LOGOS", "${!storeScreenshots}")
        // Only the languages the app is written in: no library translation ships for any other locale.
        androidResources {
            localeFilters += listOf("en", "fr")
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    signingConfigs {
        create("dev") {
            storeFile = file("../dev.keystore")
            storePassword = "devdev"
            keyAlias = "dev"
            keyPassword = "devdev"
        }
        create("prod") {
            val keystoreFilePath = findProperty("playstore.keystore.file") as? String
            storeFile = keystoreFilePath?.let(::file)
            storePassword = findProperty("playstore.keystore.password") as? String
            keyAlias = "resume_android"
            keyPassword = findProperty("playstore.keystore.key_password") as? String
        }
    }

    buildTypes {
        getByName("debug") {
            applicationIdSuffix = ".debug"
            signingConfig = signingConfigs.getByName("dev")
        }
        getByName("release") {
            // we allow dev signing config in release build when not in CI to allow release builds on dev machine
            val ciBuild = (findProperty("ci") as? String).toBoolean()
            signingConfig = if (signingConfigs.getByName("prod").storeFile == null && !ciBuild) {
                signingConfigs.getByName("dev")
            } else {
                signingConfigs.getByName("prod")
            }

            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = isPublishedBuild
            }

            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

}

// Offline mode downloads no SPDX text: license_config/licenses vendors the texts of the allowed licenses.
// A dependency bringing a license outside the allow-list fails the build instead of shipping unreviewed.
aboutLibraries {
    collect {
        configPath = file("$rootDir/license_config")
        offlineMode = true
        fetchRemoteLicense = true
        fetchRemoteFunding = false
        includePlatform = false
    }
    library {
        duplicationMode = DuplicateMode.MERGE
        duplicationRule = DuplicateRule.SIMPLE
    }
    license {
        strictMode = StrictMode.FAIL
        allowedLicenses.addAll(
            "Apache-2.0",
            "MIT",
            "BSD-3-Clause",
            "Android Software Development Kit License",
            "ASDKL",
            "Play Core Software Development Kit Terms of Service",
            "PCSDKToS",
        )
    }
}

// The AboutLibraries core ships Java 21 bytecode: the toolchain is 21, the target stays 17 like the rest of the app.
kotlin {
    jvmToolchain(21)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

configurations.matching { it.name.startsWith("debugUnitTest") }.configureEach {
    exclude(group = "com.mikepenz", module = "aboutlibraries-core-android")
}

dependencies {
    // developer tools: canned answers of the resume source
    debugImplementation(libs.ktor.client.mock)

    testImplementation(libs.junit)
    testImplementation(testFixtures(projects.jsonResume))
    // The Android variant of AboutLibraries reads its blob with org.json, which the Android stub throws on in unit
    // tests: the JVM variant reads it with kotlinx.serialization instead.
    testImplementation(libs.about.libraries.core.jvm)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.mockk)
    androidTestImplementation(libs.androidx.testRunner)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.bundles.kotlinx.coroutines)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.androidx.browser)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.google.play.app.update)
    implementation(libs.androidx.datastore.preferences)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.bundles.coil)

    implementation(projects.designSystem)
    implementation(projects.diagnostics)

    implementation(projects.jsonResume)
    implementation(platform(libs.ktor.bom))
    implementation(libs.bundles.ktor.client)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.about.libraries.core)

    // release only: debug builds log to Logcat and never send reports
    releaseImplementation(platform(libs.firebase.bom))
    releaseImplementation(libs.firebase.crashlytics)
    releaseImplementation(libs.firebase.analytics)
}
