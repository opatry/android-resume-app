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

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** The desk a sheet of paper lies on. */
val Desk = Color(0xFFC9B0E6)

/** The hard shadow a sheet casts on the desk or on another sheet. */
val PaperShadow = Color(0xFFA98ACB)

/** The hard shadow of a dark slip: deeper than [PaperShadow], which would read as a light edge under it. */
val SlipShadow = Color(0xFF8A63AD)

private val Paper = Color(0xFFFFFFFF)
private val Ink = Color(0xFF25113D)

/**
 * The tie colour, the only part of the theme that changes with the build type.
 * [primary] is the tie colour at tone 40, dark enough for white text. It matches `brand_tint` in `brand_colors.xml`.
 */
enum class BrandTint(
    val primary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val inversePrimary: Color,
) {
    Orange(
        primary = Color(0xFFB42902),
        primaryContainer = Color(0xFFFFDAD2),
        onPrimaryContainer = Color(0xFF3C0700),
        inversePrimary = Color(0xFFFFB4A2),
    ),
    Teal(
        primary = Color(0xFF006A61),
        primaryContainer = Color(0xFF84F6E6),
        onPrimaryContainer = Color(0xFF00201D),
        inversePrimary = Color(0xFF66D9CA),
    ),
    ;

    companion object {
        fun forBuild(isDebug: Boolean): BrandTint = if (isDebug) Teal else Orange
    }
}

fun resumeColorScheme(tint: BrandTint): ColorScheme = lightColorScheme(
    primary = tint.primary,
    onPrimary = Paper,
    primaryContainer = tint.primaryContainer,
    onPrimaryContainer = tint.onPrimaryContainer,
    inversePrimary = tint.inversePrimary,
    secondary = Color(0xFF61317E),
    onSecondary = Paper,
    secondaryContainer = Color(0xFFF5D9FF),
    onSecondaryContainer = Color(0xFF30004A),
    tertiary = Color(0xFF6A5585),
    onTertiary = Paper,
    tertiaryContainer = Color(0xFFEEDCFF),
    onTertiaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEEDCFF),
    onSurfaceVariant = Color(0xFF523D6B),
    surfaceTint = tint.primary,
    inverseSurface = Color(0xFF35134A),
    inverseOnSurface = Color(0xFFF8EDFF),
    error = Color(0xFFBA1A1A),
    onError = Paper,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF846D9F),
    outlineVariant = Color(0xFFD6BCF3),
    scrim = Color(0xFF000000),
    surfaceBright = Paper,
    surfaceDim = Color(0xFFE4D6F0),
    surfaceContainerLowest = Paper,
    surfaceContainerLow = Color(0xFFFCF7FF),
    surfaceContainer = Color(0xFFF7EFFD),
    surfaceContainerHigh = Color(0xFFF1E6FA),
    surfaceContainerHighest = Color(0xFFEBDDF7),
)
