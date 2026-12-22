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

package net.opatry.resume

import org.junit.Assert.assertEquals
import org.junit.Test

class SplashExitTest {
    @Test
    fun `given an animation still running, when the app is ready, then the splash waits for the rest`() {
        // Given
        val startMillis = 10_000L

        // When
        val remaining = remainingSplashMillis(
            startMillis = startMillis,
            durationMillis = 700,
            nowMillis = 10_500,
            animationsEnabled = true,
        )

        // Then
        assertEquals(200L, remaining)
    }

    @Test
    fun `given an animation already over, when the app is ready, then the splash leaves at once`() {
        // Given
        val startMillis = 10_000L

        // When
        val remaining = remainingSplashMillis(
            startMillis = startMillis,
            durationMillis = 700,
            nowMillis = 12_000,
            animationsEnabled = true,
        )

        // Then
        assertEquals(0L, remaining)
    }

    @Test
    fun `given animations turned off, when the app is ready, then the splash leaves at once`() {
        // Given
        val startMillis = 10_000L

        // When
        val remaining = remainingSplashMillis(
            startMillis = startMillis,
            durationMillis = 700,
            nowMillis = 10_100,
            animationsEnabled = false,
        )

        // Then
        assertEquals(0L, remaining)
    }

    @Test
    fun `given no animated icon, when the app is ready, then the splash leaves at once`() {
        // Given
        val startMillis = 0L

        // When
        val remaining = remainingSplashMillis(
            startMillis = startMillis,
            durationMillis = 0,
            nowMillis = 10_000,
            animationsEnabled = true,
        )

        // Then
        assertEquals(0L, remaining)
    }

    @Test
    fun `given a clock set back during launch, when the app is ready, then the wait never exceeds the animation`() {
        // Given
        val startMillis = 10_000L

        // When
        val remaining = remainingSplashMillis(
            startMillis = startMillis,
            durationMillis = 700,
            nowMillis = 1_000,
            animationsEnabled = true,
        )

        // Then
        assertEquals(700L, remaining)
    }
}
