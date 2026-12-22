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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import kotlinx.coroutines.launch
import net.opatry.resume.R
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.paper.PaperBar
import net.opatry.resume.designsystem.paper.PaperBarItem
import net.opatry.resume.designsystem.paper.PaperNavDisplay
import net.opatry.resume.designsystem.paper.SectionPresence
import net.opatry.resume.designsystem.paper.detailSheet
import net.opatry.resume.designsystem.paper.sectionSheet
import net.opatry.resume.model.Resume
import net.opatry.resume.presentation.navigation.Route
import net.opatry.resume.presentation.navigation.TopLevelBackStack
import net.opatry.resume.presentation.navigation.visibleSections

private val Route.Section.label: Int
    get() = when (this) {
        Route.Profile -> R.string.section_profile
        Route.Work -> R.string.section_work
        Route.Projects -> R.string.section_projects
        Route.Skills -> R.string.section_skills
    }

private val Route.Section.icon: ImageVector
    get() = when (this) {
        Route.Profile -> LucideIcons.User
        Route.Work -> LucideIcons.Briefcase
        Route.Projects -> LucideIcons.Package
        Route.Skills -> LucideIcons.Wrench
    }

/**
 * The resume as sheets of paper: each section is a tab of the bottom bar, and a job or a project is a detail laid
 * over its section and over the bar.
 */
@Composable
fun ResumeNavigation(resume: Resume) {
    val sections = remember(resume) { resume.visibleSections() }
    val backStack = rememberSaveable(saver = TopLevelBackStack.Saver) { TopLevelBackStack(sections.first()) }
    val listStates = sections.associateWith { rememberLazyListState() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val density = LocalDensity.current
    val presence = remember { SectionPresence() }
    var barHeight by remember { mutableStateOf(82.dp) }

    Box(Modifier.fillMaxSize()) {
        // Below the sheets, so that a detail covers it.
        PaperBar(
            items = sections.map { PaperBarItem(stringResource(it.label), it.icon) },
            selectedIndex = sections.indexOf(backStack.section),
            onSelect = { index ->
                val section = sections[index]
                if (backStack.select(section)) {
                    scope.launch { listStates.getValue(section).animateScrollToItem(0) }
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { barHeight = with(density) { it.height.toDp() } }
                .windowInsetsPadding(
                    WindowInsets.navigationBars.union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                )
                .padding(start = 18.dp, top = 10.dp, end = 18.dp, bottom = 10.dp),
            enabled = backStack.isAtSectionRoot,
            slipPosition = { presence.position(default = sections.indexOf(backStack.section)) },
        )

        PaperNavDisplay(
            backStack = backStack.entries,
            onBack = backStack::goBack,
            sectionPadding = sheetPadding(bottom = barHeight),
            detailPadding = sheetPadding(),
            dismissLabel = stringResource(R.string.dismiss),
            presence = presence,
            pile = {
                // The clip sticks out of the profile sheet, so it stays in sight while another sheet covers that one.
                if (resume.profile?.pictureUrl != null) {
                    ClipBend(listStates.getValue(Route.Profile), isVisible = {
                        !presence.isOnScreen(sections.indexOf(Route.Profile))
                    })
                }
            },
        ) { route ->
            when (route) {
                is Route.Section -> NavEntry(route, metadata = sectionSheet(order = sections.indexOf(route))) {
                    val listState = listStates.getValue(route)
                    when (route) {
                        Route.Profile -> resume.profile?.let { ProfileSection(it, listState, uriHandler::openUri) }
                        Route.Work -> JobList(resume.jobs, listState) { backStack.open(Route.Job(it)) }
                        Route.Projects -> ProjectList(resume.projects, listState) { backStack.open(Route.Project(it)) }
                        Route.Skills -> SkillList(resume.skills, listState)
                    }
                }

                is Route.Detail -> NavEntry(route, metadata = detailSheet()) {
                    when (route) {
                        is Route.Job -> resume.jobs.getOrNull(route.index)?.let {
                            JobDetail(it, onBack = backStack::goBack, onOpenLink = uriHandler::openUri)
                        }

                        is Route.Project -> resume.projects.getOrNull(route.index)?.let {
                            ProjectDetail(it, onBack = backStack::goBack, onOpenLink = uriHandler::openUri)
                        }
                    }
                }
            }
        }
    }
}
