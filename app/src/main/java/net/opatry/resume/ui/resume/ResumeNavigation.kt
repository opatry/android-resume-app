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

package net.opatry.resume.ui.resume

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import kotlinx.coroutines.launch
import net.opatry.resume.BuildConfig
import net.opatry.resume.R
import net.opatry.resume.data.AppUpdateTrace
import net.opatry.resume.designsystem.paper.PaperNavDisplay
import net.opatry.resume.designsystem.paper.SectionPresence
import net.opatry.resume.designsystem.paper.detailSheet
import net.opatry.resume.designsystem.paper.pagedDetailSheet
import net.opatry.resume.designsystem.paper.sectionSheet
import net.opatry.resume.model.Resume
import net.opatry.resume.presentation.language.AppLanguageViewModel
import net.opatry.resume.presentation.navigation.Route
import net.opatry.resume.presentation.navigation.TopLevelBackStack
import net.opatry.resume.presentation.navigation.visibleSections
import net.opatry.resume.ui.about.AboutDetail
import net.opatry.resume.ui.component.DetailPager
import net.opatry.resume.ui.component.HeaderPin
import net.opatry.resume.ui.credits.CreditsDetail
import net.opatry.resume.ui.developer.DeveloperDetail
import net.opatry.resume.ui.profile.ClipBend
import net.opatry.resume.ui.profile.ProfileReveal
import net.opatry.resume.ui.profile.ProfileSection
import net.opatry.resume.ui.projects.ProjectDetail
import net.opatry.resume.ui.projects.ProjectList
import net.opatry.resume.ui.projects.ProjectListHeaders
import net.opatry.resume.ui.skills.SkillList
import net.opatry.resume.ui.work.JobDetail
import net.opatry.resume.ui.work.JobList
import net.opatry.resume.ui.work.JobListHeaders
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

/** Under a sheet without a bar: as much desk as on its sides, clear of the system bar. */
@Composable
private fun loneSheetBottom(): Dp = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding() + 14.dp

/** How far below its place the bar starts when the resume arrives. */
private val BarRise = 24.dp

/**
 * The resume as sheets of paper: each section is a tab of the bottom bar, and a job or a project is a detail laid
 * over its section and over the bar.
 */
@Composable
internal fun ResumeNavigation(resume: Resume, reveal: ProfileReveal, barHeight: Dp, onBarHeight: (Dp) -> Unit) {
    val sections = remember(resume) { resume.visibleSections() }
    val backStack = rememberSaveable(saver = TopLevelBackStack.saver(resume)) { TopLevelBackStack(sections.first()) }
    val listStates = sections.associateWith { rememberLazyListState() }
    val profilePin = listStates[Route.Profile]?.let { remember(it) { HeaderPin(it) } }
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
            dismissLabel = stringResource(R.string.close),
            presence = presence,
            pile = {
                // The clip sticks out of the profile sheet, so it stays in sight while another sheet covers that one.
                if (profilePin != null && latest.profile?.pictureUrl != null) {
                    ClipBend(profilePin, isVisible = {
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
                                pin = profilePin ?: remember { HeaderPin(listState) },
                                reveal = reveal,
                                onOpenLink = uriHandler::openUri,
                                onOpenAbout = { backStack.open(Route.About) },
                            )
                        }
                        Route.Work -> JobList(latest.jobs, latest.education, listState) { backStack.open(Route.Job(it)) }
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
                        val languageViewModel: AppLanguageViewModel = koinViewModel()
                        LaunchedEffect(languageViewModel) { languageViewModel.loadLanguage() }
                        val language by languageViewModel.language.collectAsStateWithLifecycle()
                        val updateTrace by koinInject<AppUpdateTrace>().lines.collectAsStateWithLifecycle()
                        AboutDetail(
                            email = latest.profile?.email ?: stringResource(R.string.contact_email_fallback),
                            language = language.takeIf { languageViewModel.isSupported },
                            onBack = backStack::goBack,
                            onOpenLink = uriHandler::openUri,
                            onLanguageSelected = languageViewModel::selectLanguage,
                            onCredits = { backStack.open(Route.Credits) },
                            onDeveloper = if (BuildConfig.DEBUG) ({ backStack.open(Route.Developer) }) else null,
                            updateTrace = updateTrace,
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
