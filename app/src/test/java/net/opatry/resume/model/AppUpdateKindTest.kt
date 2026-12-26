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

package net.opatry.resume.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppUpdateKindTest {

    @Test
    fun `given a hotfix priority, when the kind is chosen, then the update is immediate`() {
        // Given
        val priority = 5

        // When
        val kind = appUpdateKindFor(priority, setOf(AppUpdateKind.Flexible, AppUpdateKind.Immediate))

        // Then
        assertEquals(AppUpdateKind.Immediate, kind)
    }

    @Test
    fun `given a bugfix priority, when the kind is chosen, then the update is flexible`() {
        // Given
        val priority = 3

        // When
        val kind = appUpdateKindFor(priority, setOf(AppUpdateKind.Flexible, AppUpdateKind.Immediate))

        // Then
        assertEquals(AppUpdateKind.Flexible, kind)
    }

    @Test
    fun `given a feature priority, when the kind is chosen, then the update is flexible`() {
        // Given
        val priority = 1

        // When
        val kind = appUpdateKindFor(priority, setOf(AppUpdateKind.Flexible, AppUpdateKind.Immediate))

        // Then
        assertEquals(AppUpdateKind.Flexible, kind)
    }

    @Test
    fun `given no priority, when the kind is chosen, then there is no offer`() {
        // Given
        val priority = 0

        // When
        val kind = appUpdateKindFor(priority, setOf(AppUpdateKind.Flexible, AppUpdateKind.Immediate))

        // Then
        assertEquals(AppUpdateKind.None, kind)
    }

    @Test
    fun `given a hotfix Play does not let block the app, when the kind is chosen, then the update is flexible`() {
        // Given
        val allowedKinds = setOf(AppUpdateKind.Flexible)

        // When
        val kind = appUpdateKindFor(priority = 5, allowedKinds)

        // Then
        assertEquals(AppUpdateKind.Flexible, kind)
    }

    @Test
    fun `given a bugfix Play only allows as immediate, when the kind is chosen, then there is no offer`() {
        // Given
        val allowedKinds = setOf(AppUpdateKind.Immediate)

        // When
        val kind = appUpdateKindFor(priority = 3, allowedKinds)

        // Then
        assertEquals(AppUpdateKind.None, kind)
    }
}
