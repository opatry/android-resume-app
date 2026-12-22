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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import net.opatry.resume.designsystem.theme.Motion
import net.opatry.resume.designsystem.theme.PaperShadow

/** How much wider than its track the strip is, on each side. */
private val Overhang = 1.dp
private val Slant = 4.dp
private val ShadowX = 1.dp
private val ShadowY = 1.5.dp

/**
 * A known wait: a coloured strip of paper, cut at a slant, laid over a blank one.
 * For a wait whose end is unknown, use [PaperclipIndicator].
 *
 * @param progress from 0 to 1; what lies outside is brought back to the nearest end
 * @param contentDescription what is progressing, or null when a text next to it already says so
 */
@Composable
fun PaperProgressBar(
    progress: Float,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    thickness: Dp = 8.dp,
) {
    val colors = MaterialTheme.colorScheme
    val target = progress.coerceIn(0f, 1f)
    val shown by animateFloatAsState(target, tween(Motion.PROGRESS_MS), label = "paper_progress")

    Canvas(
        modifier
            .progressSemantics(target)
            .then(
                if (contentDescription == null) {
                    Modifier
                } else {
                    Modifier.semantics { this.contentDescription = contentDescription }
                },
            )
            .defaultMinSize(minWidth = 48.dp)
            .fillMaxWidth()
            .height(thickness + Overhang * 2 + ShadowY),
    ) {
        val track = Size(size.width, thickness.toPx())
        val top = Overhang.toPx()
        drawRect(PaperShadow, Offset(0.5.dp.toPx(), top + 1.dp.toPx()), track)
        drawRect(colors.surfaceContainerHighest, Offset(0f, top), track)

        if (shown > 0f) {
            val end = size.width * shown
            val strip = stripPath(end, ProgressStrip.slant(end, Slant.toPx()), track.height + top * 2)
            // The strip grows from the reading start, but the light does not turn: its shadow always falls right.
            fromStart { translate(shadowX(), ShadowY.toPx()) { drawPath(strip, colors.inverseSurface) } }
            fromStart { drawPath(strip, colors.primary) }
        }
    }
}

private fun DrawScope.shadowX(): Float = if (layoutDirection == LayoutDirection.Rtl) -ShadowX.toPx() else ShadowX.toPx()

private inline fun DrawScope.fromStart(crossinline block: DrawScope.() -> Unit) {
    if (layoutDirection == LayoutDirection.Rtl) scale(scaleX = -1f, scaleY = 1f) { block() } else block()
}

/** Cut by hand: its long edges are not quite parallel. */
private fun DrawScope.stripPath(end: Float, slant: Float, height: Float) = Path().apply {
    moveTo(0f, 0.4.dp.toPx())
    lineTo(end, 0f)
    lineTo(end - slant, height)
    lineTo(0f, height)
    close()
}
