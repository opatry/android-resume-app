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

package net.opatry.resume.designsystem.component

import androidx.compose.material3.SnackbarDuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnackbarRulesTest {

    @Test
    fun `given each duration, when a slip is shown, then it should stay as long as a Material snackbar`() {
        // Given
        val durations = listOf(SnackbarDuration.Short, SnackbarDuration.Long, SnackbarDuration.Indefinite)

        // When
        val millis = durations.map(SnackbarRules::millis)

        // Then
        assertEquals(listOf(4_000L, 10_000L, Long.MAX_VALUE), millis)
    }

    @Test
    fun `given a short action and a normal font, when laid out, then the action should sit beside the message`() {
        // Given
        val label = "Retry"

        // When
        val isOnNewLine = SnackbarRules.isActionOnNewLine(label, fontScale = 1f)

        // Then
        assertFalse(isOnNewLine)
    }

    @Test
    fun `given a large font, when a slip has an action, then the action should move below the message`() {
        // Given
        val label = "Retry"

        // When
        val isOnNewLine = SnackbarRules.isActionOnNewLine(label, fontScale = 1.5f)

        // Then
        assertTrue(isOnNewLine)
    }

    @Test
    fun `given a long action label, when laid out, then the action should move below the message`() {
        // Given
        val label = "Try loading again"

        // When
        val isOnNewLine = SnackbarRules.isActionOnNewLine(label, fontScale = 1f)

        // Then
        assertTrue(isOnNewLine)
    }

    @Test
    fun `given a large font, when a slip has no action, then no line should be added for one`() {
        // Given
        val label: String? = null

        // When
        val isOnNewLine = SnackbarRules.isActionOnNewLine(label, fontScale = 2f)

        // Then
        assertFalse(isOnNewLine)
    }
}
