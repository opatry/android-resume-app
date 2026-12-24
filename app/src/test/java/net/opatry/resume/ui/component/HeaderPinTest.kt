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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeaderPinTest {
    @Test
    fun `given a header that takes a third of the sheet, when measuring it, then it should stay pinned`() {
        // Given
        val headerHeight = 320

        // When
        val isPinned = HeaderPin.leavesRoom(headerHeight, sheetHeight = 960)

        // Then
        assertTrue(isPinned)
    }

    @Test
    fun `given a small window with a large font, when the header takes most of the sheet, then it should scroll away`() {
        // Given
        val headerHeight = 700

        // When
        val isPinned = HeaderPin.leavesRoom(headerHeight, sheetHeight = 960)

        // Then
        assertFalse(isPinned)
    }

    @Test
    fun `given a pinned header, when the content scrolls, then it should lift little by little and stop there`() {
        // Given
        val offsets = listOf(0, 25, 100, 400)

        // When
        val lifts = offsets.map { HeaderPin.lift(firstItem = 0, offset = it, distance = 100f) }

        // Then
        assertEquals(listOf(0f, 0.25f, 1f, 1f), lifts)
    }

    @Test
    fun `given the first item is gone, when the next one is at the top, then the header should stay lifted`() {
        // Given
        val firstItem = 1

        // When
        val lift = HeaderPin.lift(firstItem, offset = 0, distance = 100f)

        // Then
        assertEquals(1f, lift)
    }
}
