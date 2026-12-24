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

package net.opatry.resume.ui.projects

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.model.Project
import net.opatry.resume.ui.component.ListLogoSize
import net.opatry.resume.ui.component.ProjectLogo
import net.opatry.resume.ui.component.SectionContent
import net.opatry.resume.ui.component.SheetMargin
import net.opatry.resume.ui.component.SheetRow
import net.opatry.resume.ui.component.label

/** What comes before the first project in its list: the title and the introduction. */
internal const val ProjectListHeaders = 2

@Composable
fun ProjectList(projects: List<Project>, listState: LazyListState, onProject: (index: Int) -> Unit) {
    SectionContent(stringResource(R.string.section_projects), listState) {
        item {
            SelectionContainer(Modifier.padding(start = SheetMargin, end = SheetMargin, bottom = 16.dp)) {
                Text(stringResource(R.string.projects_intro), style = MaterialTheme.typography.bodyLarge)
            }
        }
        itemsIndexed(projects) { index, project ->
            SheetRow(
                position = index,
                title = project.name ?: stringResource(R.string.untitled),
                onClick = { onProject(index) },
                supporting = project.period?.label(),
                leading = { ProjectLogo(project.name.orEmpty(), index, ListLogoSize) },
            )
        }
    }
}
