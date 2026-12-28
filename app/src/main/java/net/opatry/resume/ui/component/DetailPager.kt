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

package net.opatry.resume.ui.component

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.drop
import net.opatry.resume.designsystem.paper.PaperPager

/**
 * The details of a section, from the [opened] one on. The list below follows: going back shows the item that was being
 * read, even when it was out of sight in the list.
 *
 * @param listHeaders how many items come before the first detail in the list
 * @param onPageSettled called once for each page the reader settles on, not again when the screen is recreated
 */
@Composable
internal fun <T> DetailPager(
    details: List<T>,
    opened: Int,
    listState: LazyListState,
    listHeaders: Int,
    onPageSettled: (position: Int) -> Unit,
    detail: @Composable (position: Int, detail: T) -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = opened) { details.size }
    val reportedPage = rememberSaveable { mutableIntStateOf(NO_PAGE) }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (page != reportedPage.intValue) {
                reportedPage.intValue = page
                onPageSettled(page)
            }
        }
    }

    LaunchedEffect(pagerState, listState, listHeaders) {
        // The list already shows the detail that was opened from it.
        snapshotFlow { pagerState.settledPage }.drop(1).collect { listState.keepInSight(it + listHeaders) }
    }
    PaperPager(pagerState) { detail(it, details[it]) }
}

private const val NO_PAGE = -1

/** The list is not on screen meanwhile, so its layout is the one it was left with. */
private fun LazyListState.keepInSight(index: Int) {
    val items = layoutInfo.visibleItemsInfo
    val target = listTarget(
        index = index,
        items = items.map { ListItemBounds(it.index, it.offset, it.size) },
        viewport = layoutInfo.viewportEndOffset,
    )
    requestScrollToItem(target.index, target.scrollOffset)
}
