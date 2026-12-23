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

internal data class ListItemBounds(val index: Int, val offset: Int, val size: Int)

internal data class ListTarget(val index: Int, val scrollOffset: Int)

/**
 * Where a list goes to have the item at [index] in sight: it stays as [items] show it when that item is among them in
 * full, else it brings the item a third of the way down, clear of the strip across the top.
 */
internal fun listTarget(index: Int, items: List<ListItemBounds>, viewport: Int): ListTarget {
    val isInSight = items.any { it.index == index && it.offset >= 0 && it.offset + it.size <= viewport }
    val first = items.firstOrNull()
    return if (isInSight && first != null) {
        ListTarget(first.index, -first.offset)
    } else {
        ListTarget(index, -viewport / 3)
    }
}
