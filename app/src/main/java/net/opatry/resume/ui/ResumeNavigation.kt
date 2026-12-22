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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import net.opatry.resume.model.Resume
import net.opatry.resume.presentation.navigation.Route
import net.opatry.resume.presentation.navigation.back
import net.opatry.resume.presentation.navigation.openDetail
import net.opatry.resume.presentation.navigation.openSection
import net.opatry.resume.presentation.navigation.routesSerializersModule

private val routesConfiguration = SavedStateConfiguration { serializersModule = routesSerializersModule }

/**
 * The resume as Home (the section list) with its sections and their details. Predictive back and the transitions come
 * from NavDisplay; the list-detail strategy places the panes by window size.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ResumeNavigation(resume: Resume, modifier: Modifier = Modifier) {
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(routesConfiguration, Route.Home)
    val sceneStrategy = rememberListDetailSceneStrategy<NavKey>()
    val uriHandler = LocalUriHandler.current

    fun currentRoutes(): List<Route> = backStack.filterIsInstance<Route>()

    fun replaceStack(routes: List<Route>) {
        backStack.clear()
        backStack.addAll(routes)
    }

    NavDisplay(
        backStack = backStack,
        onBack = { replaceStack(currentRoutes().back()) },
        modifier = modifier,
        sceneStrategies = listOf(sceneStrategy),
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
        entryProvider = { key ->
            when (val route = key as Route) {
                Route.Home -> NavEntry(
                    route,
                    metadata = ListDetailSceneStrategy.listPane(
                        detailPlaceholder = {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.choose_section))
                            }
                        },
                    ),
                ) {
                    SectionList(resume) { section -> replaceStack(currentRoutes().openSection(section)) }
                }

                Route.Profile -> NavEntry(route, metadata = ListDetailSceneStrategy.detailPane()) {
                    resume.profile?.let { profile -> ProfileSection(profile, uriHandler::openUri) }
                }

                Route.Work -> NavEntry(route, metadata = ListDetailSceneStrategy.detailPane()) {
                    JobList(resume.jobs) { index -> replaceStack(currentRoutes().openDetail(Route.Job(index))) }
                }

                is Route.Job -> NavEntry(route, metadata = ListDetailSceneStrategy.extraPane()) {
                    resume.jobs.getOrNull(route.index)?.let { job -> JobDetail(job) }
                }

                Route.Projects -> NavEntry(route, metadata = ListDetailSceneStrategy.detailPane()) {
                    ProjectList(resume.projects) { index ->
                        replaceStack(currentRoutes().openDetail(Route.Project(index)))
                    }
                }

                is Route.Project -> NavEntry(route, metadata = ListDetailSceneStrategy.extraPane()) {
                    resume.projects.getOrNull(route.index)?.let { project ->
                        ProjectDetail(project, uriHandler::openUri)
                    }
                }

                Route.Skills -> NavEntry(route, metadata = ListDetailSceneStrategy.detailPane()) {
                    SkillList(resume.skills)
                }
            }
        },
    )
}
