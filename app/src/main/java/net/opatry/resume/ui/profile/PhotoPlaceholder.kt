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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate

/** Greys of the paper scraps, from the hair to the background. */
private val Hair = Color(0xFF4C4A4F)
private val HairLight = Color(0xFF6D6A71)
private val Shade = Color(0xFF8C8990)
private val Skin = Color(0xFFA8A6AB)
private val Shirt = Color(0xFFC4C3C6)
private val ShirtLight = Color(0xFFDBDADC)
private val Background = Color(0xFFEDEDEE)
private val ScrapShadow = Color(0x4D16051F)

/** The scraps are laid out on a print of this size. */
private const val PRINT_WIDTH = 76f
private const val PRINT_HEIGHT = 88f

private class Scrap(val color: Color, vararg val points: Float) {
    fun toPath() = Path().apply {
        moveTo(points[0], points[1])
        for (i in 2 until points.size step 2) lineTo(points[i], points[i + 1])
        close()
    }
}

/** Exported from `design/loading-and-photo.html`, from the bottom scrap to the top one. */
private val Scraps = listOf(
    Scrap(Shirt, 8.0f, 91.9f, 14.9f, 80.9f, 34.8f, 72.7f, 38.8f, 77.7f, 33.0f, 91.7f),
    Scrap(ShirtLight, 36.3f, 92.3f, 42.1f, 79.2f, 52.1f, 75.1f, 56.3f, 92.1f),
    Scrap(Shirt, 58.1f, 91.8f, 54.1f, 73.8f, 62.1f, 69.8f, 78.1f, 79.8f, 82.1f, 91.8f),
    Scrap(Shade, 36.8f, 63.1f, 55.8f, 50.0f, 57.8f, 67.0f, 40.8f, 76.1f),
    Scrap(Skin, 20.1f, 30.0f, 35.1f, 25.9f, 33.2f, 46.9f, 23.3f, 50.9f),
    Scrap(Shirt, 37.1f, 25.0f, 52.0f, 30.1f, 54.9f, 44.2f, 35.9f, 40.9f),
    Scrap(Shade, 35.2f, 43.3f, 55.1f, 47.0f, 54.1f, 50.5f, 35.1f, 47.8f),
    Scrap(Skin, 24.0f, 53.6f, 34.0f, 49.6f, 52.0f, 53.2f, 45.0f, 63.1f, 37.0f, 67.1f, 29.0f, 62.1f),
    Scrap(HairLight, 16.1f, 31.1f, 20.1f, 16.1f, 41.1f, 7.1f, 37.1f, 20.1f, 26.1f, 25.1f),
    Scrap(Hair, 40.9f, 8.5f, 54.9f, 12.1f, 60.9f, 27.1f, 57.8f, 43.1f, 52.9f, 29.1f, 41.9f, 21.0f),
    Scrap(Shade, 20.8f, 15.0f, 33.8f, 7.0f, 44.8f, 5.9f, 29.8f, 13.0f),
)

/** Someone, pieced from scraps of grey paper. Placed like the head of a portrait, so that one fades in over it. */
@Composable
internal fun PhotoPlaceholder(modifier: Modifier = Modifier) {
    val scraps = remember { Scraps.map { it.color to it.toPath() } }
    Canvas(modifier.clipToBounds()) {
        drawRect(Background)
        scale(size.width / PRINT_WIDTH, size.height / PRINT_HEIGHT, pivot = Offset.Zero) {
            scraps.forEach { (color, path) ->
                translate(left = 0.6f, top = 1.1f) { drawPath(path, ScrapShadow) }
                drawPath(path, color)
            }
        }
    }
}
