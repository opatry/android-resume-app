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

package net.opatry.resume.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import net.opatry.resume.R
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.model.Resume
import net.opatry.resume.presentation.navigation.Route
import net.opatry.resume.presentation.navigation.back
import net.opatry.resume.presentation.navigation.openDetail
import net.opatry.resume.presentation.navigation.openTab
import net.opatry.resume.presentation.navigation.routesSerializersModule
import net.opatry.resume.presentation.navigation.visibleSections

private val routesConfiguration = SavedStateConfiguration { serializersModule = routesSerializersModule }

private class Tab(val route: Route, val label: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab(Route.Profile, R.string.section_profile, LucideIcons.User),
    Tab(Route.Work, R.string.section_work, LucideIcons.Briefcase),
    Tab(Route.Projects, R.string.section_projects, LucideIcons.Package),
    Tab(Route.Skills, R.string.section_skills, LucideIcons.Wrench),
)

/**
 * The resume as bottom-bar tabs (rail on wide windows). Each tab is a section; Work and Projects open their details
 * beside the list on wide windows and on top of it otherwise. Predictive back and the transitions come from NavDisplay.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ResumeNavigation(resume: Resume) {
    val start = resume.visibleSections().first()
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(routesConfiguration, start)
    val sceneStrategy = rememberListDetailSceneStrategy<NavKey>()
    val uriHandler = LocalUriHandler.current

    fun currentRoutes(): List<Route> = backStack.filterIsInstance<Route>()

    fun replaceStack(routes: List<Route>) {
        backStack.clear()
        backStack.addAll(routes)
    }

    fun goBack() = replaceStack(currentRoutes().back(start))

    // Back from a detail or a tab other than the start tab goes to the start tab before the app is left.
    BackHandler(enabled = currentRoutes().back(start) != currentRoutes()) { goBack() }

    val visibleTabs = tabs.filter { tab -> tab.route in resume.visibleSections() }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            visibleTabs.forEach { tab ->
                item(
                    selected = currentRoutes().firstOrNull() == tab.route,
                    onClick = { replaceStack(currentRoutes().openTab(tab.route)) },
                    icon = { Icon(tab.icon, contentDescription = null) },
                    label = { Text(stringResource(tab.label)) },
                )
            }
        },
    ) {
        ResumeFrame(profile = resume.profile) { innerPadding ->
            NavDisplay(
                backStack = backStack,
                onBack = ::goBack,
                modifier = Modifier.padding(innerPadding),
                sceneStrategies = listOf(sceneStrategy),
                entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                entryProvider = { key ->
                    when (val route = key as Route) {
                        Route.Profile -> NavEntry(route) {
                            resume.profile?.let { profile -> ProfileSection(profile, uriHandler::openUri) }
                        }

                        Route.Work -> NavEntry(route, metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { ChooseDetail() })) {
                            JobList(resume.jobs) { index -> replaceStack(currentRoutes().openDetail(Route.Job(index))) }
                        }

                        is Route.Job -> NavEntry(route, metadata = ListDetailSceneStrategy.detailPane()) {
                            resume.jobs.getOrNull(route.index)?.let { job -> JobDetail(job) }
                        }

                        Route.Projects -> NavEntry(route, metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { ChooseDetail() })) {
                            ProjectList(resume.projects) { index ->
                                replaceStack(currentRoutes().openDetail(Route.Project(index)))
                            }
                        }

                        is Route.Project -> NavEntry(route, metadata = ListDetailSceneStrategy.detailPane()) {
                            resume.projects.getOrNull(route.index)?.let { project ->
                                ProjectDetail(project, uriHandler::openUri)
                            }
                        }

                        Route.Skills -> NavEntry(route) {
                            SkillList(resume.skills)
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun ChooseDetail() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.choose_section))
    }
}
