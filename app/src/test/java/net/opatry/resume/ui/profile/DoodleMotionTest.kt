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

package net.opatry.resume.ui.profile

import org.junit.Assert.assertEquals
import org.junit.Test

class DoodleMotionTest {

    @Test
    fun `given a long and a short stroke, when the pen is half way, then only the long one should have started`() {
        // Given
        val lengths = listOf(30f, 10f)

        // When
        val drawn = DoodleMotion.drawn(progress = 0.5f, lengths)

        // Then
        assertEquals(listOf(0.667f, 0f), drawn.rounded())
    }

    @Test
    fun `given a first stroke is done, when the pen goes on, then it should stay whole while the next one grows`() {
        // Given
        val lengths = listOf(30f, 10f)

        // When
        val drawn = DoodleMotion.drawn(progress = 0.875f, lengths)

        // Then
        assertEquals(listOf(1f, 0.5f), drawn.rounded())
    }

    @Test
    fun `given animations are off, when Compose jumps to the end, then every stroke should be whole`() {
        // Given
        val lengths = listOf(31.7f, 4.1f, 40.3f)

        // When
        val drawn = DoodleMotion.drawn(progress = 1f, lengths)

        // Then
        assertEquals(listOf(1f, 1f, 1f), drawn.rounded())
    }

    @Test
    fun `given the doodle was taken away, when the rewind ends, then no ink should be left`() {
        // Given
        val lengths = listOf(30f, 10f)

        // When
        val drawn = DoodleMotion.drawn(progress = 0f, lengths)

        // Then
        assertEquals(listOf(0f, 0f), drawn.rounded())
    }

    private fun List<Float>.rounded() = map { Math.round(it * 1000) / 1000f }
}
