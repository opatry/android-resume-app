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

package net.opatry.resume.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

class PaperclipCycleTest {

    @Test
    fun `given animations are off, when Compose jumps to the end of the turn, then the whole paperclip should show`() {
        // Given
        val end = 1f

        // When
        val drawn = PaperclipCycle.drawn(end)
        val alpha = PaperclipCycle.alpha(end)

        // Then
        assertEquals(1f, drawn, 0.001f)
        assertEquals(1f, alpha, 0.001f)
    }

    @Test
    fun `given a turn restarts, when the full wire gives way to a new one, then it should be invisible`() {
        // Given
        val justBeforeRestart = 0.1399f

        // When
        val alpha = PaperclipCycle.alpha(justBeforeRestart)

        // Then
        assertEquals(0f, alpha, 0.01f)
        assertEquals(0f, PaperclipCycle.drawn(0.14f), 0.001f)
    }
}
