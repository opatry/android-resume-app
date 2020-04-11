/*
 Copyright 2020 Olivier Patry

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

object Versions {
  const val compileSdk = 29
  const val minSdk = 21
  const val targetSdk = 29

  const val kotlin_stdlib = "1.3.71"
  const val kotlin_gradle_plugin = kotlin_stdlib
  const val kotlin_coroutines = "1.3.5"

  const val appcompat = "1.1.0"
  const val androidx_core = "1.2.0"
  const val fragment = "1.2.4"
  const val recycler_view = "1.1.0"

  const val lifecycle = "2.2.0"

  const val espresso = "3.2.0"

  const val retrofit = "2.8.1"

  const val glide = "4.11.0"

  const val leakcanary = "2.2"

  const val koin = "1.0.2" // TODO migrate to Koin 2
}

object GradlePlugins {
  const val agp = "com.android.tools.build:gradle:4.1.0-alpha05"
  const val kotlin = "org.jetbrains.kotlin:kotlin-gradle-plugin:${Versions.kotlin_gradle_plugin}"
  const val oss_licenses = "com.google.android.gms:oss-licenses-plugin:0.9.5"
}

object Libs {
  const val kotlin_stdlib = "org.jetbrains.kotlin:kotlin-stdlib:${Versions.kotlin_stdlib}"
  const val kotlin_coroutines_core = "org.jetbrains.kotlinx:kotlinx-coroutines-core:${Versions.kotlin_coroutines}"
  const val kotlin_coroutines_android = "org.jetbrains.kotlinx:kotlinx-coroutines-android:${Versions.kotlin_coroutines}"

  const val koin_android = "org.koin:koin-android:${Versions.koin}"
  const val koin_androidx_viewmodel = "org.koin:koin-androidx-viewmodel:${Versions.koin}"

  const val appcompat = "androidx.appcompat:appcompat:${Versions.appcompat}"
  const val annotation = "androidx.annotation:annotation:1.1.0"
  const val core_ktx = "androidx.core:core-ktx:${Versions.androidx_core}"
  const val fragment = "androidx.fragment:fragment:${Versions.fragment}"
  const val fragment_ktx = "androidx.fragment:fragment-ktx:${Versions.fragment}"
  const val swipe_refresh_layout = "androidx.swiperefreshlayout:swiperefreshlayout:1.0.0"
  const val recycler_view = "androidx.recyclerview:recyclerview:${Versions.recycler_view}"
  const val lifecycle_viewmodel_ktx = "androidx.lifecycle:lifecycle-viewmodel-ktx:${Versions.lifecycle}"
  const val lifecycle_livedata_ktx = "androidx.lifecycle:lifecycle-livedata-ktx:${Versions.lifecycle}"

  const val material = "com.google.android.material:material:1.1.0-rc02"
  const val constraint_layout = "androidx.constraintlayout:constraintlayout:1.1.3"

  const val gms_oss_licenses = "com.google.android.gms:play-services-oss-licenses:16.0.2"

  const val retrofit = "com.squareup.retrofit2:retrofit:${Versions.retrofit}"
  const val retrofit_converter_gson = "com.squareup.retrofit2:converter-gson:${Versions.retrofit}"

  const val glide = "com.github.bumptech.glide:glide:${Versions.glide}"
  const val glide_compiler = "com.github.bumptech.glide:compiler:${Versions.glide}"

  const val gson = "com.google.code.gson:gson:2.8.6"

  const val leakcanary = "com.squareup.leakcanary:leakcanary-android:${Versions.leakcanary}"
}

object TestLibs {
  const val junit = "junit:junit:4.12"
  const val junit_android_ext = "androidx.test.ext:junit:1.1.1"

  const val kotlin_coroutines_test = "org.jetbrains.kotlinx:kotlinx-coroutines-test:${Versions.kotlin_coroutines}"
  const val android_core_testing = "androidx.arch.core:core-testing:2.1.0"

  const val espresso_core = "androidx.test.espresso:espresso-core:${Versions.espresso}"
  const val espresso_contrib = "androidx.test.espresso:espresso-contrib:${Versions.espresso}"
  const val espresso_intents = "androidx.test.espresso:espresso-intents:${Versions.espresso}"
  const val espresso_idling_resource = "androidx.test.espresso-idling-resource:${Versions.espresso}"
  const val test_runner = "androidx.test:runner:1.2.0"
  const val test_rules = "androidx.test:rules:1.2.0"
  const val fragment_testing = "androidx.fragment:fragment-testing:1.1.0"

  const val mockwebserver = "com.squareup.okhttp3:mockwebserver:3.14.7"
  const val okhttp3 = "com.squareup.okhttp3:okhttp:3.14.7"

  const val leakcanary_android_instrumentation = "com.squareup.leakcanary:leakcanary-android-instrumentation:${Versions.leakcanary}"
}
