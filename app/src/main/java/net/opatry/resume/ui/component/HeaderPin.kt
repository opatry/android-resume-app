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

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Whether the header of a section stays in place while its [listState] scrolls. */
@Stable
internal class HeaderPin(val listState: LazyListState) {
    var isPinned by mutableStateOf(true)
        private set

    fun onMeasured(headerHeight: Int, sheetHeight: Int) {
        isPinned = leavesRoom(headerHeight, sheetHeight)
    }

    /** How far the content went under the header, from 0 to 1, which takes a scroll of [distance]. */
    fun lift(distance: Float): Float = lift(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset, distance)

    companion object {
        /** In a small window or with a large font, a pinned header would leave no room to read the rest. */
        fun leavesRoom(headerHeight: Int, sheetHeight: Int): Boolean = headerHeight * 2 <= sheetHeight

        fun lift(firstItem: Int, offset: Int, distance: Float): Float =
            if (firstItem > 0) 1f else (offset / distance).coerceAtMost(1f)
    }
}
