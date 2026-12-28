package net.opatry.resume.presentation.navigation

import net.opatry.resume.diagnostics.AnalyticsEvent.ScreenView
import net.opatry.resume.diagnostics.AnalyticsEvent.ScreenView.Screen

/**
 * The screen a route shows, as the analytics plan names it. A job or a project is measured page by page, where
 * the reader settles on it, so those routes have no screen of their own here. The developer tools are not measured.
 */
fun Route.screenView(): ScreenView? = when (this) {
    Route.Profile -> ScreenView(Screen.Profile)
    Route.Work -> ScreenView(Screen.Work)
    Route.Projects -> ScreenView(Screen.Projects)
    Route.Skills -> ScreenView(Screen.Skills)
    Route.About -> ScreenView(Screen.About)
    Route.Credits -> ScreenView(Screen.Credits)
    is Route.Job, is Route.Project, Route.Developer -> null
}
