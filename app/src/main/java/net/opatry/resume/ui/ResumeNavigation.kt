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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.navigation3.runtime.NavEntry
import kotlinx.coroutines.launch
import net.opatry.resume.BuildConfig
import net.opatry.resume.R
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.paper.PaperBar
import net.opatry.resume.designsystem.paper.PaperBarItem
import net.opatry.resume.designsystem.paper.PaperNavDisplay
import net.opatry.resume.designsystem.paper.SectionPresence
import net.opatry.resume.designsystem.paper.detailSheet
import net.opatry.resume.designsystem.paper.pagedDetailSheet
import net.opatry.resume.designsystem.paper.sectionSheet
import net.opatry.resume.model.Resume
import net.opatry.resume.presentation.navigation.Route
import net.opatry.resume.presentation.navigation.TopLevelBackStack
import net.opatry.resume.presentation.navigation.visibleSections

/** Under a sheet without a bar: as much desk as on its sides, clear of the system bar. */
@Composable
private fun loneSheetBottom(): Dp = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding() + 14.dp

/** How far below its place the bar starts when the resume arrives. */
private val BarRise = 24.dp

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
 * The bottom bar where it lies on the desk. [onHeight] gives the room it takes, system bars included.
 */
@Composable
internal fun BoxScope.ResumeBar(
    sections: List<Route.Section>,
    selected: Route.Section,
    onHeight: (Dp) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSelect: (Route.Section) -> Unit = {},
    slipPosition: () -> Float = { sections.indexOf(selected).toFloat() },
) {
    val density = LocalDensity.current
    PaperBar(
        items = sections.map { PaperBarItem(stringResource(it.label), it.icon) },
        selectedIndex = sections.indexOf(selected),
        onSelect = { onSelect(sections[it]) },
        modifier = modifier
            .align(Alignment.BottomCenter)
            .onSizeChanged { onHeight(with(density) { it.height.toDp() }) }
            .windowInsetsPadding(
                WindowInsets.navigationBars.union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            )
            .padding(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 6.dp),
        enabled = enabled,
        slipPosition = slipPosition,
    )
}

/**
 * The resume as sheets of paper: each section is a tab of the bottom bar, and a job or a project is a detail laid
 * over its section and over the bar.
 */
@Composable
internal fun ResumeNavigation(resume: Resume, reveal: ProfileReveal, barHeight: Dp, onBarHeight: (Dp) -> Unit) {
    val sections = remember(resume) { resume.visibleSections() }
    val backStack = rememberSaveable(saver = TopLevelBackStack.saver(resume)) { TopLevelBackStack(sections.first()) }
    val listStates = sections.associateWith { rememberLazyListState() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val presence = remember { SectionPresence() }
    // The navigation keeps the content lambda an entry was first given: it has to read a state to see a newer resume.
    val latest by rememberUpdatedState(resume)
    // A single tab leads nowhere: without a bar, the sheet takes its room while the resume appears.
    val hasBar = sections.size > 1
    val sectionBottom = if (hasBar) barHeight else lerp(barHeight, loneSheetBottom(), reveal.overall())

    Box(Modifier.fillMaxSize()) {
        // Below the sheets, so that a detail covers it.
        if (hasBar) {
            ResumeBar(
                sections = sections,
                selected = backStack.section,
                onHeight = onBarHeight,
                modifier = Modifier.graphicsLayer {
                    alpha = reveal.overall()
                    translationY = BarRise.toPx() * (1f - alpha)
                },
                enabled = backStack.isAtSectionRoot,
                onSelect = { section ->
                    if (backStack.select(section)) {
                        scope.launch { listStates.getValue(section).animateScrollToItem(0) }
                    }
                },
                slipPosition = { presence.position(default = sections.indexOf(backStack.section)) },
            )
        }

        PaperNavDisplay(
            backStack = backStack.entries,
            onBack = backStack::goBack,
            sectionPadding = sheetPadding(bottom = sectionBottom),
            detailPadding = sheetPadding(),
            dismissLabel = stringResource(R.string.dismiss),
            presence = presence,
            pile = {
                // The clip sticks out of the profile sheet, so it stays in sight while another sheet covers that one.
                if (latest.profile?.pictureUrl != null) {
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
                        Route.Profile -> latest.profile?.let {
                            ProfileSection(
                                profile = it,
                                listState = listState,
                                reveal = reveal,
                                onOpenLink = uriHandler::openUri,
                                onOpenAbout = { backStack.open(Route.About) },
                            )
                        }
                        Route.Work -> JobList(latest.jobs, listState) { backStack.open(Route.Job(it)) }
                        Route.Projects -> ProjectList(latest.projects, listState) { backStack.open(Route.Project(it)) }
                        Route.Skills -> SkillList(latest.skills, listState)
                    }
                }

                is Route.Detail -> when (route) {
                    is Route.Job -> NavEntry(route, metadata = pagedDetailSheet()) {
                        DetailPager(
                            details = latest.jobs,
                            opened = route.index,
                            listState = listStates.getValue(Route.Work),
                            listHeaders = JobListHeaders,
                        ) { position, job ->
                            JobDetail(job, position, onBack = backStack::goBack, onOpenLink = uriHandler::openUri)
                        }
                    }

                    is Route.Project -> NavEntry(route, metadata = pagedDetailSheet()) {
                        DetailPager(
                            details = latest.projects,
                            opened = route.index,
                            listState = listStates.getValue(Route.Projects),
                            listHeaders = ProjectListHeaders,
                        ) { position, project ->
                            ProjectDetail(project, position, onBack = backStack::goBack, onOpenLink = uriHandler::openUri)
                        }
                    }

                    Route.About -> NavEntry(route, metadata = detailSheet()) {
                        AboutDetail(
                            email = latest.profile?.email ?: stringResource(R.string.contact_email_fallback),
                            onBack = backStack::goBack,
                            onOpenLink = uriHandler::openUri,
                            onCredits = { backStack.open(Route.Credits) },
                            onDeveloper = if (BuildConfig.DEBUG) ({ backStack.open(Route.Developer) }) else null,
                        )
                    }

                    Route.Credits -> NavEntry(route, metadata = detailSheet()) {
                        CreditsDetail(onBack = backStack::goBack, onOpenLink = uriHandler::openUri)
                    }

                    Route.Developer -> NavEntry(route, metadata = detailSheet()) {
                        DeveloperDetail(onBack = backStack::goBack)
                    }
                }
            }
        }
    }
}
