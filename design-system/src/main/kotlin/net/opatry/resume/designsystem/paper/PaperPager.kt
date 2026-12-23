/*
 Copyright 2026 Olivier Patry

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

package net.opatry.resume.designsystem.paper

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** The desk between two pages. Less than the margin around a sheet, so that the edge of a sibling shows. */
private val PageGap = 8.dp

/** What [PaperNavDisplay] hands to the [PaperPager] of an entry, in place of the sheet it draws for the others. */
internal class PagedSheet(
    val padding: PaddingValues,
    val dismissLabel: String,
    val onDismiss: () -> Unit,
    val pose: () -> SheetPose,
    val peek: () -> Float,
    val hasLanded: Boolean,
)

internal val LocalPagedSheet = compositionLocalOf<PagedSheet> {
    error("A PaperPager is the content of an entry with the pagedDetailSheet() metadata")
}

/**
 * Sibling details side by side on the desk, one sheet of paper each. The sheet follows the finger, and the edges of the
 * previous and next ones show on its sides. To be used as the content of an entry with [pagedDetailSheet].
 *
 * Only the page on screen travels with the navigation: the others slip in once it has landed.
 */
@Composable
fun PaperPager(state: PagerState, page: @Composable (index: Int) -> Unit) {
    val sheet = LocalPagedSheet.current
    val edge = remember(state) { PaperEdge(state) }
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1

    HorizontalPager(
        state = state,
        modifier = Modifier.fillMaxSize(),
        contentPadding = sheet.padding,
        pageSpacing = PageGap,
        userScrollEnabled = state.pageCount > 1,
        overscrollEffect = edge,
    ) { index ->
        val isCurrent = index == state.currentPage
        // Blank until then: composing the siblings must not slow the landing down, and only their edge shows.
        val isPrinted = isCurrent || sheet.hasLanded || state.isScrollInProgress
        PaperSheet(
            role = SheetRole.Detail,
            dismissLabel = sheet.dismissLabel,
            onDismiss = sheet.onDismiss,
            modifier = Modifier.fillMaxSize(),
            pose = {
                val distance = direction * state.getOffsetDistanceInPages(index)
                val travel = if (isCurrent) sheet.pose() else SheetMotion.peek(sheet.peek(), distance)
                SheetMotion.turn(distance) + SheetMotion.resist(edge.pull) + travel
            },
        ) {
            Box(Modifier.fillMaxSize()) { if (isPrinted) page(index) }
        }
    }
}

/** The first and last pages hold back when pulled further, then fall back into place. */
private class PaperEdge(private val state: PagerState) : OverscrollEffect {
    /** How far the finger went without a page to turn, as a fraction of the page width. */
    var pull by mutableFloatStateOf(0f)
        private set

    private var fallBack: Job? = null

    override val isInProgress: Boolean get() = pull != 0f

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        val width = state.layoutInfo.pageSize
        if (source != NestedScrollSource.UserInput || width == 0) return performScroll(delta)

        fallBack?.cancel()
        val released = Offset(SheetMotion.release(pull * width, delta.x), 0f)
        val available = delta - released
        val left = available.x - performScroll(available).x
        pull += (released.x + left) / width
        return delta
    }

    override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
        coroutineScope {
            fallBack = launch {
                animate(
                    initialValue = pull,
                    targetValue = 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                ) { value, _ -> pull = value }
            }
            performFling(velocity)
        }
    }
}
