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

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import net.opatry.resume.designsystem.paper.PaperStrip
import net.opatry.resume.designsystem.paper.pinnedPaper

/** Text margin inside a sheet. The items of Material lists bring 16 dp of their own. */
internal val SheetMargin = 22.dp

/** Like the margin of a printed page: the room left under the last line, once scrolled to the end. */
internal val PrintMargin = 16.dp

/** The scroll that lifts a pinned header to its full height. */
private val LiftDistance = 32.dp

/** Between the buttons of a sheet, and around them. */
internal val ActionSpacing = 20.dp

/**
 * The content of a section sheet: [header] is printed first, and a strip with [title] takes over once it has
 * scrolled away.
 *
 * With a [pin], [header] stays in place instead, and the content slides under it, as long as it leaves enough room.
 */
@Composable
internal fun SectionContent(
    title: String,
    listState: LazyListState,
    pin: HeaderPin? = null,
    header: @Composable () -> Unit = { SheetTitle(title) },
    content: LazyListScope.() -> Unit,
) {
    val isPinned = pin?.isPinned == true
    var headerHeight by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val titleTop = with(density) { TitleTop.roundToPx() }
    val titleBottom = with(density) { TitleBottom.roundToPx() }
    val isHeaderGone by remember(listState, isPinned) {
        derivedStateOf {
            val headerOffset = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == 0 }?.offset
            !isPinned && titleHiddenShare(headerOffset, headerHeight, titleTop, titleBottom) >= StripShare
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sheetHeight = constraints.maxHeight
        val measured = if (pin == null) Modifier else Modifier.onSizeChanged { pin.onMeasured(it.height, sheetHeight) }

        Column {
            if (pin != null && isPinned) {
                Box(
                    measured
                        .fillMaxWidth()
                        // Its shadow falls on the content.
                        .zIndex(1f)
                        .pinnedPaper { pin.lift(LiftDistance.toPx()) }
                        // A drag that starts on the header scrolls as well.
                        .scrollable(listState, Orientation.Vertical, reverseDirection = true),
                ) {
                    header()
                }
            }
            LazyColumn(
                Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(bottom = PrintMargin + 8.dp),
            ) {
                if (!isPinned) item { Box(measured.onSizeChanged { headerHeight = it.height }) { header() } }
                content()
            }
        }
        PaperStrip(title, isVisible = isHeaderGone)
    }
}

@Composable
private fun SheetTitle(title: String) {
    Text(
        title,
        Modifier
            .padding(start = SheetMargin, top = TitleTop, end = SheetMargin, bottom = TitleBottom)
            .semantics { heading() },
        style = MaterialTheme.typography.headlineLarge,
    )
}

/** The space above and below a title in its header. */
private val TitleTop = 26.dp
private val TitleBottom = 16.dp

/** The share of the title out of sight from which the strip takes over. */
private const val StripShare = 0.85f

/**
 * How much of the title is out of sight, from 0 to 1. A [headerOffset] of null means the header itself has gone.
 * The title is the header without its [titleTop] and [titleBottom] around it.
 */
internal fun titleHiddenShare(headerOffset: Int?, headerHeight: Int, titleTop: Int, titleBottom: Int): Float {
    if (headerOffset == null) return 1f
    val titleHeight = headerHeight - titleTop - titleBottom
    if (titleHeight <= 0) return 0f
    val hidden = -headerOffset - titleTop
    return (hidden.toFloat() / titleHeight).coerceIn(0f, 1f)
}
