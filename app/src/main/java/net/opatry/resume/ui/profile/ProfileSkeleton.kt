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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import net.opatry.resume.ui.component.ActionSpacing
import net.opatry.resume.ui.component.SheetMargin
import net.opatry.resume.ui.component.fadeWithOverhang

private val RestHeight = 0.5.dp
private val WaveLift = 0.8.dp
private val LandingDrop = 5.dp
private val ButtonWidth = 146.dp
private val AboutButtonWidth = 198.dp
private val ChipHeight = 26.dp

private enum class Grey(val paper: Color, val shadow: Color) {
    Strong(Color(0xFFCCCACE), Color(0xFFA3A0A6)),
    Medium(Color(0xFFD6D5D7), Color(0xFFADABB0)),
    Light(Color(0xFFE6E5E6), Color(0xFFBDBBBF)),
}

/** Lengths are made up, as parts of the width: the text is not known yet. */
private val JobTitleLines = listOf(0.77f, 0.83f)
private val DescriptionLines = listOf(0.96f, 0.95f, 0.9f, 0.98f, 0.93f, 0.87f, 0.68f, 0.97f)
private val InterestLines = listOf(listOf(0.18f, 0.2f, 0.16f, 0.22f), listOf(0.28f))

/** The place of each strip in the wave, from top to bottom. */
private const val FIRST_JOB_TITLE = 3
private val FirstDescription = FIRST_JOB_TITLE + JobTitleLines.size
private val LanguagesIndex = FirstDescription + DescriptionLines.size
private val ButtonIndex = LanguagesIndex + 1
private val InterestsTitleIndex = ButtonIndex + 1
private val FirstInterests = InterestsTitleIndex + 1
private val AboutIndex = FirstInterests + InterestLines.size

/**
 * The profile before it is written: blank strips where its text goes, with the line heights of that text.
 * Each strip fades out as [reveal] brings the real item in.
 *
 * @param isPictureShown whether the real profile already draws the print
 */
@Composable
internal fun ProfileSkeleton(reveal: ProfileReveal, isPictureShown: Boolean, modifier: Modifier = Modifier) {
    val typography = MaterialTheme.typography
    val printAlpha = { reveal.landing(0) * (1f - reveal.item(ProfileItem.Picture)) }

    Box(modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .clipToBounds()
                .wrapContentHeight(Alignment.Top, unbounded = true)
                .padding(horizontal = SheetMargin),
        ) {
            Row(
                Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(PhotoGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .fadeWithOverhang { if (isPictureShown) 0f else printAlpha() }
                        .padding(start = 6.dp),
                ) {
                    PhotoPrint { PhotoPlaceholder(Modifier.fillMaxSize()) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LocationGap)) {
                    TextStrip(
                        reveal,
                        index = 1,
                        ProfileItem.Name,
                        Grey.Strong,
                        widthFraction = 0.8f,
                        height = 24.dp,
                        lineHeight = typography.headlineLarge.lineHeight,
                        modifier = Modifier.fillMaxWidth(),
                        alignment = Alignment.Center,
                    )
                    TextStrip(
                        reveal,
                        index = 2,
                        ProfileItem.Name,
                        Grey.Light,
                        widthFraction = 0.6f,
                        height = 11.dp,
                        lineHeight = typography.bodyLarge.lineHeight,
                        modifier = Modifier.fillMaxWidth(),
                        alignment = Alignment.Center,
                    )
                }
            }
            Column(Modifier.padding(top = 18.dp)) {
                JobTitleLines.forEachIndexed { line, width ->
                    val index = FIRST_JOB_TITLE + line
                    val lineHeight = typography.titleLarge.lineHeight
                    TextStrip(reveal, index, ProfileItem.JobTitle, Grey.Medium, width, 18.dp, lineHeight)
                }
            }
            Column(Modifier.padding(vertical = 12.dp)) {
                DescriptionLines.forEachIndexed { line, width ->
                    val index = FirstDescription + line
                    val lineHeight = typography.bodyLarge.lineHeight
                    TextStrip(reveal, index, ProfileItem.Description, Grey.Light, width, 11.dp, lineHeight)
                }
            }
            TextStrip(
                reveal,
                LanguagesIndex,
                ProfileItem.Description,
                Grey.Light,
                widthFraction = 0.66f,
                height = 11.dp,
                lineHeight = typography.bodyLarge.lineHeight,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            Strip(
                reveal,
                index = ButtonIndex,
                item = ProfileItem.Button,
                grey = Grey.Light,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = ActionSpacing, end = 3.dp)
                    .width(ButtonWidth)
                    .height(52.dp),
            )
            Column(
                // The shadow of the button above takes 4 dp more.
                Modifier.padding(top = InterestsSpacing + 4.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TextStrip(
                    reveal,
                    InterestsTitleIndex,
                    ProfileItem.Interests,
                    Grey.Medium,
                    widthFraction = 0.55f,
                    height = 18.dp,
                    lineHeight = typography.titleLarge.lineHeight,
                )
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    InterestLines.forEachIndexed { line, widths ->
                        ChipStrips(reveal, FirstInterests + line, widths)
                    }
                }
            }
            // The About button of the profile, at its end.
            Strip(
                reveal,
                index = AboutIndex,
                item = ProfileItem.Interests,
                grey = Grey.Light,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = ActionSpacing)
                    .width(AboutButtonWidth)
                    .height(52.dp),
            )
        }
        if (!isPictureShown) {
            ClipLoop(Modifier.fadeWithOverhang(printAlpha))
            ClipBend(rememberLazyListState(), Modifier.fadeWithOverhang(printAlpha))
        }
    }
}

/** A line of chips, which land and move together. */
@Composable
private fun ChipStrips(reveal: ProfileReveal, index: Int, widths: List<Float>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        widths.forEach { width ->
            Strip(
                reveal,
                index,
                ProfileItem.Interests,
                Grey.Light,
                Modifier.weight(width).height(ChipHeight * LocalDensity.current.fontScale),
            )
        }
        Spacer(Modifier.weight(1f - widths.sum()))
    }
}

/** A strip in the middle of a line of text, which grows with the font size. */
@Composable
private fun TextStrip(
    reveal: ProfileReveal,
    index: Int,
    item: ProfileItem,
    grey: Grey,
    widthFraction: Float,
    height: Dp,
    lineHeight: TextUnit,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.CenterStart,
) {
    val density = LocalDensity.current
    Box(modifier.height(with(density) { lineHeight.toDp() }), contentAlignment = alignment) {
        Strip(reveal, index, item, grey, Modifier.fillMaxWidth(widthFraction).height(height * density.fontScale))
    }
}

@Composable
private fun Strip(reveal: ProfileReveal, index: Int, item: ProfileItem, grey: Grey, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val landed = reveal.landing(index)
        val alpha = landed * (1f - reveal.item(item))
        if (alpha == 0f) return@Canvas
        val wave = reveal.wave(index)
        // Two neighbours never lean the same way.
        val slant = (if (index % 2 == 0) 0.45.dp else (-0.35).dp).toPx()
        val strip = Path().apply {
            moveTo(0f, slant)
            lineTo(size.width, -slant)
            lineTo(size.width, size.height + slant / 2)
            lineTo(0f, size.height - slant / 2)
            close()
        }
        val shadow = (RestHeight + WaveLift * wave).toPx()
        translate(top = -LandingDrop.toPx() * (1f - landed) - WaveLift.toPx() * wave * 0.7f) {
            translate(left = shadow * 0.55f, top = shadow) { drawPath(strip, grey.shadow, alpha) }
            drawPath(strip, grey.paper, alpha)
        }
    }
}
