import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.jetbrains.kotlin.compose.compiler) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.koin.compiler.plugin) apply false
    alias(libs.plugins.kover)
}

val koverProjects = listOf(
    projects.app,
    projects.designSystem,
    projects.diagnostics,
    projects.jsonResume,
)

dependencies {
    koverProjects.onEach { koverProject ->
        kover(koverProject)
    }
}

val koverExcludedClasses = listOf(
    // Compose screens, navigation wiring and the Compose previews: they need an Android runtime
    "net.opatry.resume.ui.*",
    "net.opatry.resume.ComposableSingletons*",
    "net.opatry.resume.MainActivity*",
    "net.opatry.resume.ResumeApp*",
    // Koin modules: they only wire the graph, which the app starts and the ViewModels and repositories cover
    "net.opatry.resume.di.*",
    // Navigation 3 route keys: generated serializers and the sealed keys, the back stack logic is tested in RouteStack
    "net.opatry.resume.presentation.navigation.Route",
    "net.opatry.resume.presentation.navigation.Route\$*",
    // Compose theme, typography, components and icons: they need an Android runtime, their logic is visual
    "net.opatry.resume.designsystem.*",
    // Splash exit listener on the platform SplashScreen: needs an Android runtime; the timing it uses is not covered here
    "net.opatry.resume.SplashExitKt",
    // android.util.Log wrapper of AppLogger: needs an Android runtime; the logger contract is tested through fakes
    "net.opatry.resume.diagnostics.LogcatAppLogger*",
    // ConnectivityManager wrapper: needs an Android runtime; when to retry is decided in ResumeViewModel, tested with a fake
    "net.opatry.resume.data.AndroidConnectionMonitor*",
)

kover {
    currentProject {
        createVariant("coverage") {}
    }

    reports {
        filters {
            excludes {
                androidGeneratedClasses()
                classes(*koverExcludedClasses.toTypedArray())
            }
        }

        variant("coverage") {
            verify {
                rule("Instruction coverage") {
                    minBound(
                        minValue = 95,
                        coverageUnits = CoverageUnit.INSTRUCTION
                    )
                }
                rule("Line coverage") {
                    minBound(
                        minValue = 95,
                        coverageUnits = CoverageUnit.LINE
                    )
                }
                rule("Branch coverage") {
                    minBound(
                        minValue = 95,
                        coverageUnits = CoverageUnit.BRANCH
                    )
                }
            }
        }
    }
}

subprojects {
    if (project.name in koverProjects.map { it.name }) {
        project.afterEvaluate {
            apply(plugin = libs.plugins.kover.get().pluginId)
            kover {
                currentProject {
                    createVariant("coverage") {
                        addWithDependencies("debug", optional = true)
                    }
                }
            }
        }
    }
}
