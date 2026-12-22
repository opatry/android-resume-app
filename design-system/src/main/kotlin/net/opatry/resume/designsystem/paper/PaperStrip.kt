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

package net.opatry.resume.designsystem.paper

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.opatry.resume.designsystem.theme.Motion
import net.opatry.resume.designsystem.theme.PaperShadow

private const val StripTilt = -0.5f
private val Overhang = 7.dp

/**
 * Top bar of a section: a narrow strip that lands across the top of the sheet once its printed title has scrolled
 * away. It sticks out of the sheet, except when another sheet covers it.
 */
@Composable
fun PaperStrip(title: String, isVisible: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val cover = LocalSheetCover.current
    val landed = animateFloatAsState(if (isVisible) 1f else 0f, tween(Motion.STRIP_MS), label = "paper_strip")

    Box(
        modifier
            .fillMaxWidth()
            .graphicsLayer {
                // Far enough to clear the status bar as well.
                translationY = (landed.value - 1f) * size.height * 3
                rotationZ = StripTilt * (1f - cover())
                alpha = if (landed.value == 0f) 0f else 1f
            }
            .drawBehind {
                val overhang = Overhang.toPx() * (1f - cover())
                val topLeft = Offset(-overhang, -overhang / 2)
                val stripSize = Size(size.width + overhang * 2, size.height + overhang / 2)
                val shadow = SheetPose.RestHeight.toPx()
                drawRect(PaperShadow, topLeft + Offset(shadow / 2, shadow), stripSize)
                drawRect(lerp(colors.surface, colors.surfaceContainerHighest, cover()), topLeft, stripSize)
            }
            .heightIn(min = 48.dp)
            .padding(horizontal = 22.dp, vertical = 8.dp)
            // The title is already on the sheet for a screen reader.
            .clearAndSetSemantics {},
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
