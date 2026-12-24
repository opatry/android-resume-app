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
import org.junit.Test

class TitleHiddenShareTest {
    // A header of 142 px: 26 px above the title, 16 px below it, so a title of 100 px.
    private val titleTop = 26
    private val titleBottom = 16
    private val headerHeight = 142

    @Test
    fun `given the header has left the list, when measuring the title, then it should be fully hidden`() {
        // Given
        val headerOffset = null

        // When
        val share = titleHiddenShare(headerOffset, headerHeight, titleTop, titleBottom)

        // Then
        assertEquals(1f, share, 0.0001f)
    }

    @Test
    fun `given the list is at the top, when measuring the title, then none of it should be hidden`() {
        // Given
        val headerOffset = 0

        // When
        val share = titleHiddenShare(headerOffset, headerHeight, titleTop, titleBottom)

        // Then
        assertEquals(0f, share, 0.0001f)
    }

    @Test
    fun `given the title is half scrolled away, when measuring it, then half should be hidden`() {
        // Given
        val headerOffset = -(26 + 50)

        // When
        val share = titleHiddenShare(headerOffset, headerHeight, titleTop, titleBottom)

        // Then
        assertEquals(0.5f, share, 0.0001f)
    }

    @Test
    fun `given the title is 94 percent scrolled away, when measuring it, then 94 percent should be hidden`() {
        // Given
        val headerOffset = -(26 + 94)

        // When
        val share = titleHiddenShare(headerOffset, headerHeight, titleTop, titleBottom)

        // Then
        assertEquals(0.94f, share, 0.0001f)
    }

    @Test
    fun `given the title is 95 percent scrolled away, when measuring it, then 95 percent should be hidden`() {
        // Given
        val headerOffset = -(26 + 95)

        // When
        val share = titleHiddenShare(headerOffset, headerHeight, titleTop, titleBottom)

        // Then
        assertEquals(0.95f, share, 0.0001f)
    }

    @Test
    fun `given the title is scrolled past its whole height, when measuring it, then it should be capped at fully hidden`() {
        // Given
        val headerOffset = -200

        // When
        val share = titleHiddenShare(headerOffset, headerHeight, titleTop, titleBottom)

        // Then
        assertEquals(1f, share, 0.0001f)
    }

    @Test
    fun `given a header not measured yet, when measuring the title, then none of it should be hidden`() {
        // Given
        val headerOffset = -50
        val unmeasuredHeaderHeight = 0

        // When
        val share = titleHiddenShare(headerOffset, unmeasuredHeaderHeight, titleTop, titleBottom)

        // Then
        assertEquals(0f, share, 0.0001f)
    }
}
