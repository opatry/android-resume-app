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

import org.junit.Assert.assertEquals
import org.junit.Test

class ListTargetTest {
    private val items = listOf(
        ListItemBounds(index = 2, offset = -40, size = 200),
        ListItemBounds(index = 3, offset = 160, size = 200),
        ListItemBounds(index = 4, offset = 360, size = 200),
        ListItemBounds(index = 5, offset = 560, size = 200),
    )

    @Test
    fun `given a scrolled list, when the item read is in sight, then the list should stay where it was left`() {
        assertEquals(ListTarget(index = 2, scrollOffset = 40), listTarget(index = 4, items = items, viewport = 600))
    }

    @Test
    fun `given a scrolled list, when the item read is cut by an edge, then the list should bring it inside`() {
        assertEquals(ListTarget(index = 2, scrollOffset = -200), listTarget(index = 2, items = items, viewport = 600))
        assertEquals(ListTarget(index = 5, scrollOffset = -200), listTarget(index = 5, items = items, viewport = 600))
    }

    @Test
    fun `given a list, when the item read is far out of sight, then it should come a third of the way down`() {
        assertEquals(ListTarget(index = 9, scrollOffset = -200), listTarget(index = 9, items = items, viewport = 600))
    }

    @Test
    fun `given a list not laid out yet, when an item is read, then the list should go to it`() {
        assertEquals(ListTarget(index = 3, scrollOffset = 0), listTarget(index = 3, items = emptyList(), viewport = 0))
    }
}
