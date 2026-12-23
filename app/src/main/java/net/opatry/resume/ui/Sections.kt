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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.designsystem.paper.PaperDivider
import net.opatry.resume.designsystem.paper.PaperStrip
import net.opatry.resume.model.Job
import net.opatry.resume.model.Project
import net.opatry.resume.model.SkillGroup

/** Text margin inside a sheet. The items of Material lists bring 16 dp of their own. */
internal val SheetMargin = 22.dp

/** Like the margin of a printed page: the room left under the last line, once scrolled to the end. */
internal val PrintMargin = 16.dp
private val ListItemMargin = 16.dp

/** Between the buttons of a sheet, and around them. */
internal val ActionSpacing = 20.dp

/** What comes before the first job or project in its list: the title, and the introduction of the projects. */
internal const val JobListHeaders = 1
internal const val ProjectListHeaders = 2

/**
 * The content of a section sheet: [header] is printed first, and a strip with [title] takes over once it has
 * scrolled away.
 */
@Composable
internal fun SectionContent(
    title: String,
    listState: LazyListState,
    header: @Composable () -> Unit = { SheetTitle(title) },
    content: LazyListScope.() -> Unit,
) {
    val isHeaderGone by remember(listState) { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(bottom = PrintMargin + 8.dp),
        ) {
            item { header() }
            content()
        }
        PaperStrip(title, isVisible = isHeaderGone)
    }
}

@Composable
private fun SheetTitle(title: String) {
    Text(
        title,
        Modifier
            .padding(start = SheetMargin, top = 26.dp, end = SheetMargin, bottom = 16.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.headlineLarge,
    )
}

/** The logo of a job or a project in its list. */
private val ListLogoSize = 40.dp

@Composable
internal fun SheetRow(
    position: Int,
    title: String,
    onClick: () -> Unit,
    overline: String? = null,
    supporting: String? = null,
    leading: (@Composable () -> Unit)? = { Spacer(Modifier.size(24.dp)) },
    trailing: (@Composable () -> Unit)? = null,
) {
    Column {
        PaperDivider(position, Modifier.padding(horizontal = SheetMargin, vertical = 4.dp))
        // This overload is the one that lets the logo be centred on rows of any height.
        ListItem(
            onClick = onClick,
            modifier = Modifier.padding(horizontal = SheetMargin - ListItemMargin),
            leadingContent = leading,
            trailingContent = trailing,
            overlineContent = overline?.let { { Text(it) } },
            supportingContent = supporting?.let { { Text(it) } },
            verticalAlignment = Alignment.CenterVertically,
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun JobList(jobs: List<Job>, listState: LazyListState, onJob: (index: Int) -> Unit) {
    // FIXME or group by company? (might be misleading if I worked for the same company multiple times)
    SectionContent(stringResource(R.string.section_work), listState) {
        itemsIndexed(jobs) { index, job ->
            SheetRow(
                position = index,
                title = job.position ?: stringResource(R.string.untitled),
                onClick = { onJob(index) },
                overline = job.company,
                supporting = job.period.label(),
                leading = { CompanyLogo(job.company.orEmpty(), Modifier.size(ListLogoSize)) },
            )
        }
    }
}

@Composable
fun ProjectList(projects: List<Project>, listState: LazyListState, onProject: (index: Int) -> Unit) {
    SectionContent(stringResource(R.string.section_projects), listState) {
        item {
            Text(
                stringResource(R.string.projects_intro),
                Modifier.padding(start = SheetMargin, end = SheetMargin, bottom = 16.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        itemsIndexed(projects) { index, project ->
            SheetRow(
                position = index,
                title = project.name ?: stringResource(R.string.untitled),
                onClick = { onProject(index) },
                supporting = project.period.label(),
                leading = { ProjectLogo(project.name, Modifier.size(ListLogoSize), fallbackToSpacer = true) },
            )
        }
    }
}

@Composable
fun SkillList(skills: List<SkillGroup>, listState: LazyListState) {
    SectionContent(stringResource(R.string.section_skills), listState) {
        items(skills) { skill ->
            Column(
                Modifier.padding(horizontal = SheetMargin, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(skill.name ?: stringResource(R.string.untitled), style = MaterialTheme.typography.titleLarge)
                SkillKeywords(skill.keywords)
            }
        }
    }
}

@Composable
private fun SkillKeywords(keywords: List<String>) {
    FlowRow(
        verticalArrangement = Arrangement.spacedBy(7.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        keywords.forEach { keyword ->
            Text(
                keyword,
                Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
