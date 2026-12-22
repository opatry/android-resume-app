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

import org.junit.Assert.assertEquals
import org.junit.Test

class SectionPresenceTest {

    @Test
    fun `given a section at rest, when placing the slip, then it should lie on its tab`() {
        assertEquals(2f, weightedPosition(listOf(2 to 1f), default = 0), 0.001f)
    }

    @Test
    fun `given a back gesture halfway between two sections, when placing the slip, then it should be halfway too`() {
        assertEquals(1.5f, weightedPosition(listOf(0 to 0.5f, 3 to 0.5f), default = 3), 0.001f)
    }

    @Test
    fun `given a detail tossed over its section, when the section fades from view, then the slip should not move`() {
        assertEquals(1f, weightedPosition(listOf(1 to 0.2f), default = 1), 0.001f)
        assertEquals(1f, weightedPosition(emptyList(), default = 1), 0.001f)
    }
}
