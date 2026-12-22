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

import android.webkit.URLUtil
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.model.Job
import net.opatry.resume.model.Profile
import net.opatry.resume.model.ProfileLink
import net.opatry.resume.model.Project
import net.opatry.resume.model.Resume
import net.opatry.resume.model.SkillGroup
import net.opatry.resume.presentation.navigation.Route

/** The section list, shown beside or before the sections. Only sections the resume has are listed. */
@Composable
fun SectionList(resume: Resume, onSection: (Route) -> Unit) {
    LazyColumn {
        resume.profile?.let {
            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.section_profile)) },
                    modifier = Modifier.clickable { onSection(Route.Profile) },
                    leadingContent = { Icon(LucideIcons.User, null) },
                )
            }
        }
        if (resume.jobs.isNotEmpty()) {
            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.section_work)) },
                    modifier = Modifier.clickable { onSection(Route.Work) },
                    leadingContent = { Icon(LucideIcons.Briefcase, null) },
                )
            }
        }
        if (resume.projects.isNotEmpty()) {
            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.section_projects)) },
                    modifier = Modifier.clickable { onSection(Route.Projects) },
                    leadingContent = { Icon(LucideIcons.Package, null) },
                )
            }
        }
        if (resume.skills.isNotEmpty()) {
            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.section_skills)) },
                    modifier = Modifier.clickable { onSection(Route.Skills) },
                    leadingContent = { Icon(LucideIcons.Wrench, null) },
                )
            }
        }
    }
}

@Composable
fun ProfileSection(profile: Profile, onOpenLink: (String) -> Unit) {
    Column(Modifier.padding(vertical = 16.dp, horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        profile.summary?.let { summary ->
            Text(summary, style = MaterialTheme.typography.bodyLarge)
        }

        if (profile.websiteUrl != null || profile.links.isNotEmpty()) {
            LazyColumn {
                stickyHeader {
                    Text(
                        stringResource(R.string.profile_web_links),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                profile.websiteUrl?.let { website ->
                    item {
                        ListItem(
                            headlineContent = { Text(stringResource(R.string.profile_website)) },
                            modifier = Modifier.clickable { onOpenLink(website) },
                            leadingContent = { Icon(LucideIcons.Globe, null) },
                            trailingContent = { Icon(LucideIcons.ExternalLink, null) }
                        )
                    }
                }
                items(profile.links) { link ->
                    SocialLinkItem(link) { onOpenLink(link.url) }
                }
            }
        }
    }
}

@Composable
private fun SocialLinkItem(link: ProfileLink, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(link.network) },
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            socialNetworkIcon(link.network)?.let { icon ->
                Icon(icon, null)
            } ?: Spacer(Modifier.size(24.dp))
        },
        trailingContent = { Icon(LucideIcons.ExternalLink, null) }
    )
}

@Composable
fun JobList(jobs: List<Job>, onJob: (index: Int) -> Unit) {
    // FIXME or group by company? (might be misleading if I worked for the same company multiple times)
    LazyColumn(Modifier.padding(vertical = 16.dp)) {
        itemsIndexed(jobs) { index, job ->
            ListItem(
                overlineContent = { job.company?.let { Text(it) } },
                headlineContent = {
                    Text(
                        job.position ?: stringResource(R.string.untitled),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.clickable { onJob(index) },
                leadingContent = {
                    job.company?.let { CompanyLogo(it, Modifier.size(24.dp)) } ?: Spacer(Modifier.size(24.dp))
                },
                supportingContent = { Text(job.period.label()) },
            )
        }
    }
}

@Composable
fun JobDetail(job: Job) {
    val uriHandler = LocalUriHandler.current

    Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            job.company?.let { company ->
                CompanyLogo(company, Modifier.size(48.dp))
            }
            Column(verticalArrangement = Arrangement.SpaceEvenly) {
                Text(
                    job.position ?: stringResource(R.string.untitled),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(job.period.label(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }
        }
        job.summary?.let { summary ->
            Text(summary)
        }

        if (job.highlights.isNotEmpty()) {
            Text(
                stringResource(R.string.highlights),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Column {
                job.highlights.forEach { highlight ->
                    Text(" • $highlight")
                }
            }
        }

        job.websiteUrl?.let { website ->
            PaperOutlinedButton(onClick = { uriHandler.openUri(website) }, Modifier.align(Alignment.CenterHorizontally)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    job.company?.let { Text(it) }
                    Icon(LucideIcons.ExternalLink, null)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProjectList(projects: List<Project>, onProject: (index: Int) -> Unit) {
    LazyColumn(Modifier.padding(vertical = 16.dp)) {
        stickyHeader {
            Text(
                stringResource(R.string.projects_intro),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(MaterialTheme.colorScheme.background),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        itemsIndexed(projects) { index, project ->
            ListItem(
                headlineContent = {
                    Text(project.name ?: stringResource(R.string.untitled), maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                modifier = Modifier.clickable { onProject(index) },
                leadingContent = {
                    ProjectLogo(project.name, Modifier.size(24.dp), fallbackToSpacer = true)
                },
            )
        }
    }
}

@Composable
fun ProjectDetail(project: Project, onOpenLink: (String) -> Unit) {
    Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ProjectLogo(project.name, Modifier.size(48.dp), fallbackToSpacer = false)
            Column(verticalArrangement = Arrangement.SpaceEvenly) {
                Text(
                    project.name ?: stringResource(R.string.untitled),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(project.period.label(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }
        }
        project.description?.let { description ->
            Text(description)
        }

        if (project.highlights.isNotEmpty()) {
            Text(
                stringResource(R.string.highlights),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Column {
                project.highlights.forEach { highlight ->
                    if (URLUtil.isNetworkUrl(highlight)) {
                        Text(
                            buildAnnotatedString {
                                append(" • ")
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.primary,
                                        textDecoration = TextDecoration.Underline
                                    )
                                ) {
                                    append(highlight)
                                }
                            },
                            Modifier.clickable { onOpenLink(highlight) },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(" • $highlight")
                    }
                }
            }
        }

        project.url?.let { projectUrl ->
            PaperButton(onClick = { onOpenLink(projectUrl) }, Modifier.align(Alignment.CenterHorizontally)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(stringResource(R.string.learn_more))
                    Icon(LucideIcons.ExternalLink, null)
                }
            }
        }
    }
}

@Composable
fun SkillList(skills: List<SkillGroup>) {
    LazyColumn(Modifier.padding(vertical = 16.dp)) {
        items(skills) { skill ->
            ListItem(
                headlineContent = {
                    Text(skill.name ?: stringResource(R.string.untitled), style = MaterialTheme.typography.titleMedium)
                },
                supportingContent = { SkillKeywords(skill.keywords) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SkillKeywords(keywords: List<String>) {
    FlowRow(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        keywords.forEach { keyword ->
            Badge(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = .5f),
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text(keyword, Modifier.padding(2.dp))
            }
        }
    }
}
