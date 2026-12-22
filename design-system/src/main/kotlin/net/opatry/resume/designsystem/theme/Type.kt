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

package net.opatry.resume.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import net.opatry.resume.designsystem.R

private val titleFontFamily = FontFamily(
    Font(R.font.familjen_grotesk_semi_bold, FontWeight.SemiBold),
    Font(R.font.familjen_grotesk_bold, FontWeight.Bold),
)

private val contentFontFamily = FontFamily(
    Font(R.font.atkinson_hyperlegible_next_regular, FontWeight.Normal),
    Font(R.font.atkinson_hyperlegible_next_semi_bold, FontWeight.SemiBold),
    Font(R.font.atkinson_hyperlegible_next_bold, FontWeight.Bold),
)

private val baseline = Typography()

private fun TextStyle.title(weight: FontWeight) = copy(fontFamily = titleFontFamily, fontWeight = weight)

private fun TextStyle.content(weight: FontWeight) = copy(fontFamily = contentFontFamily, fontWeight = weight)

/** Slightly above body text: Material sizes its buttons at 14 sp, which looks lost in a 52 dp one. */
internal val ButtonTextStyle = baseline.labelLarge
    .content(FontWeight.SemiBold)
    .copy(fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = 0.sp)

val AppTypography = Typography(
    displayLarge = baseline.displayLarge.title(FontWeight.Bold),
    displayMedium = baseline.displayMedium.title(FontWeight.Bold),
    displaySmall = baseline.displaySmall.title(FontWeight.Bold),
    headlineLarge = baseline.headlineLarge.title(FontWeight.Bold),
    headlineMedium = baseline.headlineMedium.title(FontWeight.Bold),
    headlineSmall = baseline.headlineSmall.title(FontWeight.Bold),
    titleLarge = baseline.titleLarge.title(FontWeight.SemiBold),
    titleMedium = baseline.titleMedium.title(FontWeight.SemiBold),
    titleSmall = baseline.titleSmall.title(FontWeight.SemiBold),
    bodyLarge = baseline.bodyLarge.content(FontWeight.Normal),
    bodyMedium = baseline.bodyMedium.content(FontWeight.Normal),
    bodySmall = baseline.bodySmall.content(FontWeight.Normal),
    labelLarge = baseline.labelLarge.content(FontWeight.SemiBold),
    labelMedium = baseline.labelMedium.content(FontWeight.SemiBold),
    labelSmall = baseline.labelSmall.content(FontWeight.SemiBold),
)
