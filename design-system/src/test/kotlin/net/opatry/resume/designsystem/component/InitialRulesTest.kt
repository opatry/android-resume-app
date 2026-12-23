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

class InitialRulesTest {

    @Test
    fun `given names of companies and apps, when no logo is shown, then their first letter or digit should be`() {
        // Given
        val names = listOf("MyScript", "écran", "3D Viewer", "  «Nebo»")

        // When
        val initials = names.map(InitialRules::initial)

        // Then
        assertEquals(listOf("M", "É", "3", "N"), initials)
    }

    @Test
    fun `given a name without any letter, when no logo is shown, then the slip should stay blank`() {
        // Given
        val names = listOf("", "…")

        // When
        val initials = names.map(InitialRules::initial)

        // Then
        assertEquals(listOf("", ""), initials)
    }

    @Test
    fun `given a list longer than the colours, when it is shown, then neighbours should differ and the cycle repeat`() {
        // Given
        val positions = 0..4

        // When
        val tones = positions.map(InitialRules::tone)

        // Then
        assertEquals(
            listOf(SlipTone.Lilac, SlipTone.Tie, SlipTone.Suit, SlipTone.Lilac, SlipTone.Tie),
            tones,
        )
    }
}
