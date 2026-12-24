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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.designsystem.paper.PaperDivider
import net.opatry.resume.model.Education
import net.opatry.resume.ui.component.SheetMargin
import net.opatry.resume.ui.component.inYears
import net.opatry.resume.ui.component.label

@Composable
internal fun EducationTitle() {
    Text(
        stringResource(R.string.education),
        Modifier
            .padding(start = SheetMargin, top = 20.dp, end = SheetMargin, bottom = 8.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
}

/** Looks like the row of a job without its logo. It leads nowhere: the resume says nothing more about a degree. */
@Composable
internal fun EducationRow(position: Int, education: Education) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(Modifier.padding(horizontal = SheetMargin)) {
        PaperDivider(position, Modifier.padding(vertical = 4.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .semantics(mergeDescendants = true) {},
        ) {
            education.institution?.let { Text(it, color = colors.onSurfaceVariant, style = typography.labelSmall) }
            Text(
                education.degree ?: stringResource(R.string.untitled),
                color = colors.onSurface,
                style = typography.titleMedium,
            )
            education.period?.let {
                Text(it.inYears().label(), color = colors.onSurfaceVariant, style = typography.bodyMedium)
            }
        }
    }
}
