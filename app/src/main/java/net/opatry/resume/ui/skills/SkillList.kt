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

package net.opatry.resume.ui.skills

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.model.SkillGroup
import net.opatry.resume.ui.component.SectionContent
import net.opatry.resume.ui.component.SheetMargin

/** In degrees. Signs alternate, and the count is even, so that neighbours never lean the same way. */
private val KeywordTilts = listOf(-1f, 0.7f, -0.5f, 1f, -0.8f, 0.4f)

/** The angle of a keyword, as if laid by hand. It depends on its place only, so it never changes. */
internal fun keywordTilt(group: Int, position: Int): Float = KeywordTilts[(group + position) % KeywordTilts.size]

@Composable
fun SkillList(skills: List<SkillGroup>, listState: LazyListState) {
    SectionContent(stringResource(R.string.section_skills), listState) {
        itemsIndexed(skills) { group, skill ->
            Column(
                Modifier.padding(horizontal = SheetMargin, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(skill.name ?: stringResource(R.string.untitled), style = MaterialTheme.typography.titleLarge)
                SkillKeywords(skill.keywords, group)
            }
        }
    }
}

@Composable
private fun SkillKeywords(keywords: List<String>, group: Int) {
    FlowRow(
        verticalArrangement = Arrangement.spacedBy(7.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        keywords.forEachIndexed { position, keyword ->
            Text(
                keyword,
                Modifier
                    .graphicsLayer { rotationZ = keywordTilt(group, position) }
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
