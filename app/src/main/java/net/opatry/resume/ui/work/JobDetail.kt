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

package net.opatry.resume.ui.work

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.model.Job
import net.opatry.resume.ui.component.CompanyLogo
import net.opatry.resume.ui.component.DetailContent
import net.opatry.resume.ui.component.DetailLogoSize
import net.opatry.resume.ui.component.LinkLabel
import net.opatry.resume.ui.component.label
import net.opatry.resume.ui.links.ExternalLink
import net.opatry.resume.diagnostics.AnalyticsEvent.LinkOpen.LinkKind

/** @param position the place of the job in the list, which shows the same logo or initial */
@Composable
fun JobDetail(job: Job, position: Int, onBack: () -> Unit, onOpenLink: (ExternalLink) -> Unit) {
    DetailContent(
        parent = stringResource(R.string.section_work),
        title = job.position ?: stringResource(R.string.untitled),
        subtitle = listOfNotNull(job.company, job.period?.label()).joinToString("\n"),
        logo = { CompanyLogo(job.company.orEmpty(), position, DetailLogoSize) },
        summary = job.summary,
        highlights = job.highlights,
        onBack = onBack,
        onOpenLink = onOpenLink,
    ) {
        job.websiteUrl?.let { website ->
            PaperOutlinedButton(
                onClick = { onOpenLink(ExternalLink(website, LinkKind.Job)) },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                LinkLabel(job.company ?: stringResource(R.string.learn_more))
            }
        }
    }
}
