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

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import net.opatry.resume.R
import net.opatry.resume.model.Education
import net.opatry.resume.model.Job
import net.opatry.resume.ui.component.CompanyLogo
import net.opatry.resume.ui.component.ListLogoSize
import net.opatry.resume.ui.component.SectionContent
import net.opatry.resume.ui.component.SheetRow
import net.opatry.resume.ui.component.label

/** What comes before the first job in its list: the title. */
internal const val JobListHeaders = 1

@Composable
fun JobList(jobs: List<Job>, education: List<Education>, listState: LazyListState, onJob: (index: Int) -> Unit) {
    // FIXME or group by company? (might be misleading if I worked for the same company multiple times)
    SectionContent(stringResource(R.string.section_work), listState) {
        itemsIndexed(jobs) { index, job ->
            SheetRow(
                position = index,
                title = job.position ?: stringResource(R.string.untitled),
                onClick = { onJob(index) },
                overline = job.company,
                supporting = job.period?.label(),
                leading = { CompanyLogo(job.company.orEmpty(), index, ListLogoSize) },
            )
        }
        if (education.isNotEmpty()) {
            item { EducationTitle() }
            itemsIndexed(education) { index, item -> EducationRow(index, item) }
        }
    }
}
