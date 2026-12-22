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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The Lucide paperclip, drawn from its outer end. */
private const val PAPERCLIP =
    "m16 6-8.414 8.586a2 2 0 0 0 2.829 2.829l8.414-8.586a4 4 0 1 0-5.657-5.657l-8.379 8.551" +
        "a6 6 0 1 0 8.485 8.485l8.379-8.551"
private const val VIEWPORT = 24f
private const val IDLE_ALPHA = 0.2f
private const val CYCLE_MS = 1800

/**
 * An unknown wait: a wire draws the whole paperclip over its faint outline, holds, fades out and starts again.
 *
 * @param contentDescription null when a text next to it already says what is going on
 */
@Composable
fun PaperclipIndicator(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 3.dp,
    color: Color = LocalContentColor.current,
) {
    val outline = remember { PathParser().parsePathString(PAPERCLIP).toPath() }
    val measure = remember(outline) { PathMeasure().apply { setPath(outline, forceClosed = false) } }
    val wire = remember { Path() }
    val cycle by rememberInfiniteTransition(label = "paperclip").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(CYCLE_MS, easing = LinearEasing),
            // The first thing to see is the wire being drawn, not the end of a turn.
            initialStartOffset = StartOffset((CYCLE_MS * PaperclipCycle.FADE_END).toInt(), StartOffsetType.FastForward),
        ),
        label = "paperclip_cycle",
    )

    Canvas(
        modifier
            .then(
                if (contentDescription == null) {
                    Modifier
                } else {
                    Modifier.progressSemantics().semantics { this.contentDescription = contentDescription }
                },
            )
            .size(size),
    ) {
        val ratio = this.size.minDimension / VIEWPORT
        val stroke = Stroke(strokeWidth.toPx() / ratio, cap = StrokeCap.Round, join = StrokeJoin.Round)
        wire.rewind()
        measure.getSegment(0f, measure.length * PaperclipCycle.drawn(cycle), wire)
        scale(ratio, pivot = Offset.Zero) {
            drawPath(outline, color, alpha = IDLE_ALPHA, style = stroke)
            drawPath(wire, color, alpha = PaperclipCycle.alpha(cycle), style = stroke)
        }
    }
}
