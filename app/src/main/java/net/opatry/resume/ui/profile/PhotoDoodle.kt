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
import androidx.compose.runtime.Composable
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

/** The width of the photo inside its border, in the unit of the strokes below. */
private const val VIEWPORT_WIDTH = 76f

private const val PEN_WIDTH = 1.4f

/** Placed on the face of the actual photo, in the order a hand draws them. */
private val DoodleStrokes = listOf(
    // Lens on the far side, then the bridge, the near lens and the arm that goes to the ear
    "M27.6 38.4C27.4 34.4 25.6 33 23 33.1C19.8 33.2 18.2 35.4 18.3 39C18.4 43 20.2 45.2 23 45.1" +
        "C26 45 27.9 42.4 27.4 37.4",
    "M27.5 38.2Q29 36.4 30.8 38",
    "M30.6 38.6C30.8 33.8 34 32.8 37.6 32.9C42 33 44.8 35 44.6 39.2C44.4 43.8 41.4 46 37.4 45.8" +
        "C33 45.6 30.2 43 30.9 37.4",
    "M44.6 37.8Q49 37.6 54 39.6",
    // Outline of the moustache, from under the nose: over one half to its tip and back below, then the other half
    "M26.5 50.4C24.2 48.4 21.6 49.6 19.8 51C18.4 52 17 51.6 16.6 49.6C14.6 52.6 16.6 55.2 19.8 55" +
        "C22.8 54.8 25 54 26.6 52.8C28.8 54.4 32 55.6 35.4 55.2C39.4 54.8 42 51.8 40.2 48.4" +
        "C39.6 50.6 37.8 51.6 35.6 50.8C32.8 49.6 29.4 48 26.3 50.6",
)

internal object DoodleMotion {
    /**
     * How much of each stroke is on the paper, from 0 to 1, for a [progress] of the whole doodle: a single pen goes
     * from one stroke to the next at a constant speed, so a long stroke takes longer.
     */
    fun drawn(progress: Float, lengths: List<Float>): List<Float> {
        val inked = progress * lengths.sum()
        var before = 0f
        return lengths.map { length ->
            val share = ((inked - before) / length).coerceIn(0f, 1f)
            before += length
            share
        }
    }
}

private class PenStroke(outline: Path) {
    private val measure = PathMeasure().apply { setPath(outline, forceClosed = false) }
    private val ink = Path()

    val length = measure.length

    fun trimmed(share: Float): Path {
        ink.rewind()
        measure.getSegment(0f, length * share, ink)
        return ink
    }
}

/** Glasses and a moustache, drawn in ink over the photo. */
@Composable
internal fun PhotoDoodle(modifier: Modifier = Modifier, progress: () -> Float) {
    val strokes = remember {
        DoodleStrokes.map { PenStroke(PathParser().parsePathString(it).toPath()) }
    }
    val lengths = remember(strokes) { strokes.map(PenStroke::length) }

    Canvas(modifier) {
        val shares = DoodleMotion.drawn(progress(), lengths)
        val pen = Stroke(PEN_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round)
        scale(size.width / VIEWPORT_WIDTH, pivot = Offset.Zero) {
            strokes.forEachIndexed { index, stroke ->
                // A stroke not started yet would leave the dot of its round cap.
                if (shares[index] > 0f) {
                    drawPath(stroke.trimmed(shares[index]), Color.Black, style = pen)
                }
            }
        }
    }
}
