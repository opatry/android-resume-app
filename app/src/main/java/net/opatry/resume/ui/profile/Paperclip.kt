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

package net.opatry.resume.ui.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

/** Where the paperclip crosses the top edge of the sheet: the middle of the photo. It leans right, clear of the face. */
private val ClipCrossing = 78.dp
private const val CLIP_ANGLE = -38f

/** How far the paperclip reaches around its crossing point: sideways, above the edge and below it. */
private val ClipReach = 48.dp
private val ClipBend = 13.dp
private val ClipLoop = 48.dp

/** The part of the paperclip in front of the sheet: it scrolls with the photo. */
@Composable
internal fun ClipLoop(modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(modifier.offset(x = ClipCrossing - ClipReach).size(ClipReach * 2, ClipLoop)) {
        clipRect { drawClip(clipLoop(), ink, edge = 0f) }
    }
}

/**
 * The part of the paperclip above the top edge of the sheet: one leg goes down in front of it, the other one behind.
 * It slips behind the sheet when the photo scrolls away.
 */
@Composable
internal fun ClipBend(listState: LazyListState, modifier: Modifier = Modifier, isVisible: () -> Boolean = { true }) {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(modifier.offset(x = ClipCrossing - ClipReach, y = -ClipBend).size(ClipReach * 2, ClipBend)) {
        if (!isVisible()) return@Canvas
        val hidden = size.height + 2.dp.toPx()
        val scrolled = when (listState.firstVisibleItemIndex) {
            0 -> listState.firstVisibleItemScrollOffset.toFloat().coerceAtMost(hidden)
            else -> hidden
        }
        clipRect(top = -2.dp.toPx()) {
            translate(top = scrolled) { drawClip(clipBend(), ink, edge = size.height) }
        }
    }
}

/** Both parts lean around the same point of the [edge], so that they meet there. The caller cuts them at the edge. */
private fun DrawScope.drawClip(path: Path, ink: Color, edge: Float) {
    translate(left = center.x, top = edge) {
        rotate(CLIP_ANGLE, pivot = Offset.Zero) {
            drawPath(path, ink, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

/** In front of the sheet: from the free end, around the bottom, and up past the edge. Drawn from the crossing point. */
private fun DrawScope.clipLoop() = Path().apply {
    fun at(value: Float) = value.dp.toPx()
    moveTo(at(10f), at(14f))
    lineTo(at(10f), at(32f))
    cubicTo(at(10f), at(42.6f), at(-6f), at(42.6f), at(-6f), at(32f))
    lineTo(at(-6f), at(-6f))
}

/** Above the edge, where both legs show. Drawn from the crossing point. */
private fun DrawScope.clipBend() = Path().apply {
    fun at(value: Float) = value.dp.toPx()
    moveTo(at(-6f), at(6f))
    lineTo(at(-6f), at(-5f))
    cubicTo(at(-6f), at(-13f), at(6f), at(-13f), at(6f), at(-5f))
    lineTo(at(6f), at(10f))
}
