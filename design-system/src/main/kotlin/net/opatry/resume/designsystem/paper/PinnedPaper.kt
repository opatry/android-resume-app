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

package net.opatry.resume.designsystem.paper

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import net.opatry.resume.designsystem.theme.PaperShadow

private val LiftedHeight = 5.dp

/** The bottom edge is cut by hand, like the other pieces of paper: a little higher on the left. */
private val EdgeSlant = 3.dp

/**
 * A piece of paper that stays at the top of its sheet while the rest slides under it. At rest, with a [lift] of 0, it
 * cannot be told from the sheet. Its hard shadow grows with [lift], up to 1.
 */
@Composable
fun Modifier.pinnedPaper(lift: DrawScope.() -> Float): Modifier {
    val colors = MaterialTheme.colorScheme
    val cover = LocalSheetCover.current
    return drawBehind {
        val lifted = lift()
        if (lifted == 0f) return@drawBehind
        val shadow = LiftedHeight.toPx() * lifted
        val paper = Path().apply {
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height - EdgeSlant.toPx())
            close()
        }
        // Straight down: to the side, it would fall on the desk, which the sheet already shades.
        translate(top = shadow) { drawPath(paper, PaperShadow) }
        drawPath(paper, lerp(colors.surface, colors.surfaceContainerHighest, cover()))
    }
}
