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

package net.opatry.resume.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import net.opatry.resume.designsystem.paper.PaperStrip

/** Text margin inside a sheet. The items of Material lists bring 16 dp of their own. */
internal val SheetMargin = 22.dp

/** Like the margin of a printed page: the room left under the last line, once scrolled to the end. */
internal val PrintMargin = 16.dp

/** Between the buttons of a sheet, and around them. */
internal val ActionSpacing = 20.dp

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
