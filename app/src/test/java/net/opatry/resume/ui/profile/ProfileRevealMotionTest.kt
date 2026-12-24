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
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileRevealMotionTest {

    @Test
    fun `given the resume arrives, when it is halfway in, then items should be ahead in reading order`() {
        // Given
        val halfway = 0.5f

        // When
        val picture = ProfileRevealMotion.item(halfway, ProfileItem.Picture)
        val name = ProfileRevealMotion.item(halfway, ProfileItem.Name)
        val jobTitle = ProfileRevealMotion.item(halfway, ProfileItem.JobTitle)
        val description = ProfileRevealMotion.item(halfway, ProfileItem.Description)
        val button = ProfileRevealMotion.item(halfway, ProfileItem.Button)
        val interests = ProfileRevealMotion.item(halfway, ProfileItem.Interests)

        // Then
        assertEquals(1f, picture, 0.001f)
        assertTrue(picture > name && name > jobTitle && jobTitle > description && description > button && button > interests)
        assertEquals(0f, interests, 0.001f)
    }

    @Test
    fun `given the resume arrives, when the reveal ends, then the last item should be fully visible`() {
        // Given
        val end = 1f

        // When
        val interests = ProfileRevealMotion.item(end, ProfileItem.Interests)

        // Then
        assertEquals(1f, interests, 0.001f)
    }

    @Test
    fun `given the blank resume is laid, when its landing ends, then the last strip should lie on the sheet`() {
        // Given
        val lastStrip = 18

        // When
        val landed = ProfileRevealMotion.landing(1f, lastStrip)

        // Then
        assertEquals(1f, landed, 0.001f)
    }

    @Test
    fun `given a wave starts again, when it wraps around, then no strip should jump`() {
        // Given
        val lastStrip = 18

        // When
        val lifts = listOf(0, lastStrip).flatMap {
            listOf(ProfileRevealMotion.wave(0f, it), ProfileRevealMotion.wave(1f, it))
        }

        // Then
        lifts.forEach { assertEquals(0f, it, 0.001f) }
    }
}
