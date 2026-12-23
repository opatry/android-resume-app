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

class ProgressStripTest {

    @Test
    fun `given a wait has just begun, when the strip is shorter than its cut, then the cut should stop at the start`() {
        // Given
        val barelyStarted = 3f

        // When
        val slant = ProgressStrip.slant(end = barelyStarted, slant = 8f)

        // Then
        assertEquals(3f, slant, 0f)
    }

    @Test
    fun `given a wait is well under way, when the strip is long, then its end should be cut at the full slant`() {
        // Given
        val halfway = 200f

        // When
        val slant = ProgressStrip.slant(end = halfway, slant = 8f)

        // Then
        assertEquals(8f, slant, 0f)
    }
}
