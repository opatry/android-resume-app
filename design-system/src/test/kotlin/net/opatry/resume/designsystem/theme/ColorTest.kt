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

package net.opatry.resume.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorTest {
    @Test
    fun `given a debug build, when choosing the tint, then it should be teal`() {
        assertEquals(BrandTint.Teal, BrandTint.forBuild(isDebug = true))
    }

    @Test
    fun `given a release build, when choosing the tint, then it should be orange`() {
        assertEquals(BrandTint.Orange, BrandTint.forBuild(isDebug = false))
    }

    @Test
    fun `given any tint, when text is drawn on its background, then contrast should reach 4_5 to 1`() {
        BrandTint.entries.forEach { tint ->
            // Given
            val scheme = resumeColorScheme(tint)

            // When
            val contrasts = with(scheme) {
                mapOf(
                    "onPrimary" to contrast(onPrimary, primary),
                    "onPrimaryContainer" to contrast(onPrimaryContainer, primaryContainer),
                    "onSecondary" to contrast(onSecondary, secondary),
                    "onSecondaryContainer" to contrast(onSecondaryContainer, secondaryContainer),
                    "onTertiary" to contrast(onTertiary, tertiary),
                    "onTertiaryContainer" to contrast(onTertiaryContainer, tertiaryContainer),
                    "onSurface" to contrast(onSurface, surfaceContainerHighest),
                    "onSurfaceVariant" to contrast(onSurfaceVariant, surfaceContainerHighest),
                    "inverseOnSurface" to contrast(inverseOnSurface, inverseSurface),
                    "inversePrimary" to contrast(inversePrimary, inverseSurface),
                    "onError" to contrast(onError, error),
                    "onErrorContainer" to contrast(onErrorContainer, errorContainer),
                    "primary on surface" to contrast(primary, surfaceContainerHighest),
                    "text on desk" to contrast(onSurface, Desk),
                )
            }

            // Then
            contrasts.forEach { (role, ratio) -> assertTrue("$tint $role: $ratio", ratio >= 4.5f) }
        }
    }

    private fun contrast(first: Color, second: Color): Float {
        val (dark, light) = listOf(first.luminance(), second.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }
}
