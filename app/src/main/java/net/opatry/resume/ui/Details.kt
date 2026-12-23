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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.ButtonIcon
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.model.Job
import net.opatry.resume.model.Project

private val DetailLogoSize = 48.dp

/** @param position the place of the job in the list, which shows the same logo or initial */
@Composable
fun JobDetail(job: Job, position: Int, onBack: () -> Unit, onOpenLink: (String) -> Unit) {
    DetailContent(
        parent = stringResource(R.string.section_work),
        title = job.position ?: stringResource(R.string.untitled),
        subtitle = listOfNotNull(job.company, job.period.label()).joinToString("\n"),
        logo = { CompanyLogo(job.company.orEmpty(), position, DetailLogoSize) },
        summary = job.summary,
        highlights = job.highlights,
        onBack = onBack,
        onOpenLink = onOpenLink,
    ) {
        job.websiteUrl?.let { website ->
            PaperOutlinedButton(
                onClick = { onOpenLink(website) },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                LinkLabel(job.company ?: stringResource(R.string.learn_more))
            }
        }
    }
}

/** @param position the place of the project in the list, which shows the same logo or initial */
@Composable
fun ProjectDetail(project: Project, position: Int, onBack: () -> Unit, onOpenLink: (String) -> Unit) {
    DetailContent(
        parent = stringResource(R.string.section_projects),
        title = project.name ?: stringResource(R.string.untitled),
        subtitle = project.period.label(),
        logo = { ProjectLogo(project.name.orEmpty(), position, DetailLogoSize) },
        summary = project.description,
        highlights = project.highlights,
        onBack = onBack,
        onOpenLink = onOpenLink,
    ) {
        project.url?.let { url ->
            PaperButton(
                onClick = { onOpenLink(url) },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                LinkLabel(stringResource(R.string.learn_more))
            }
        }
    }
}

/** The content of a detail sheet: the way back to [parent], then the text, then the actions. */
@Composable
internal fun DetailContent(
    parent: String,
    title: String,
    subtitle: String,
    logo: @Composable () -> Unit,
    summary: String?,
    highlights: List<String>,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
    actions: @Composable ColumnScope.() -> Unit,
) {
    val typography = MaterialTheme.typography

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = SheetMargin, top = 10.dp, end = SheetMargin, bottom = PrintMargin + 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        DetailHeading(parent, title, subtitle, logo, onBack)
        summary?.let { Text(it, style = typography.bodyLarge) }

        if (highlights.isNotEmpty()) {
            Text(stringResource(R.string.highlights), Modifier.semantics { heading() }, style = typography.titleLarge)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                highlights.forEach { highlight -> Highlight(highlight, onOpenLink) }
            }
        }
        actions()
    }
}

/**
 * Like [DetailContent], for a detail made of rows: [content] spans the sheet and brings its own margins.
 *
 * @param titleModifier applied to the row of the logo, the title and the subtitle
 */
@Composable
internal fun DetailList(
    parent: String,
    title: String,
    subtitle: String,
    logo: @Composable () -> Unit,
    onBack: () -> Unit,
    titleModifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, bottom = PrintMargin + 16.dp),
    ) {
        item {
            Column(
                Modifier.padding(horizontal = SheetMargin),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                DetailHeading(parent, title, subtitle, logo, onBack, titleModifier)
            }
        }
        content()
    }
}

/** The way back to [parent], then what the sheet is about. */
@Composable
private fun DetailHeading(
    parent: String,
    title: String,
    subtitle: String,
    logo: @Composable () -> Unit,
    onBack: () -> Unit,
    titleModifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        Modifier
            .clickable(role = Role.Button, onClick = onBack)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            LucideIcons.ChevronLeft,
            contentDescription = stringResource(R.string.back),
            // The chevron only fills the middle of its box: this lines its tip up with the text below.
            modifier = Modifier.offset(x = (-7).dp).size(20.dp),
            tint = colors.primary,
        )
        Text(
            parent,
            Modifier.offset(x = (-7).dp),
            color = colors.primary,
            style = typography.labelLarge,
        )
    }
    Row(
        titleModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        logo()
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, Modifier.semantics { heading() }, style = typography.headlineMedium)
            Text(subtitle, color = colors.onSurfaceVariant, style = typography.bodyMedium)
        }
    }
}

@Composable
private fun Highlight(highlight: String, onOpenLink: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("•", style = MaterialTheme.typography.bodyLarge)
        if (URLUtil.isNetworkUrl(highlight)) {
            Text(
                highlight,
                Modifier.clickable { onOpenLink(highlight) },
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
                style = MaterialTheme.typography.bodyLarge,
            )
        } else {
            Text(highlight, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun LinkLabel(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label)
        ButtonIcon(LucideIcons.ExternalLink)
    }
}

/** The label of a button that starts with an icon. */
@Composable
internal fun IconLabel(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ButtonIcon(icon)
        Text(label)
    }
}
