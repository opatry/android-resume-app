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

package net.opatry.resume.designsystem.icon

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath

/** The weight of an icon that goes with bold text: the selected tab, the label of a button. Lucide icons are 1.75. */
internal const val HEAVY_STROKE = 2.25f

/** The same outline icon drawn with another weight. */
internal fun ImageVector.withStrokeWidth(width: Float): ImageVector {
    val source = this
    return ImageVector.Builder(
        name = "${source.name}.$width",
        defaultWidth = source.defaultWidth,
        defaultHeight = source.defaultHeight,
        viewportWidth = source.viewportWidth,
        viewportHeight = source.viewportHeight,
        autoMirror = source.autoMirror,
    ).apply {
        source.root.filterIsInstance<VectorPath>().forEach { path ->
            addPath(
                pathData = path.pathData,
                stroke = path.stroke,
                strokeLineWidth = width,
                strokeLineCap = path.strokeLineCap,
                strokeLineJoin = path.strokeLineJoin,
            )
        }
    }.build()
}
