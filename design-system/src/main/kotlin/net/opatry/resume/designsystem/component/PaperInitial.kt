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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp

/** How far each corner is cut in, as a fraction of the slip: from its left or right side, and from its top or bottom. */
private class SlipCut(
    private val topLeft: Pair<Float, Float>,
    private val topRight: Pair<Float, Float>,
    private val bottomRight: Pair<Float, Float>,
    private val bottomLeft: Pair<Float, Float>,
) {
    val shape: Shape = GenericShape { size, _ ->
        moveTo(size.width * topLeft.first, size.height * topLeft.second)
        lineTo(size.width * (1 - topRight.first), size.height * topRight.second)
        lineTo(size.width * (1 - bottomRight.first), size.height * (1 - bottomRight.second))
        lineTo(size.width * bottomLeft.first, size.height * (1 - bottomLeft.second))
        close()
    }
}

private val Cuts = listOf(
    SlipCut(topLeft = 0.04f to 0.08f, topRight = 0.03f to 0f, bottomRight = 0f to 0.05f, bottomLeft = 0f to 0f),
    SlipCut(topLeft = 0f to 0f, topRight = 0.05f to 0.07f, bottomRight = 0f to 0f, bottomLeft = 0.06f to 0.04f),
    SlipCut(topLeft = 0.07f to 0.02f, topRight = 0f to 0.06f, bottomRight = 0.05f to 0f, bottomLeft = 0f to 0.07f),
    SlipCut(topLeft = 0f to 0.05f, topRight = 0.02f to 0f, bottomRight = 0.07f to 0.06f, bottomLeft = 0.03f to 0f),
)

/** The size of the letter, as a fraction of the slip. */
private const val LETTER_SCALE = 0.52f

/**
 * The initial of [name] on a slip of paper, where a logo would be. Its cut and colour depend on its [position] in the
 * list only, so they never change. The name is expected next to it: accessibility services skip the slip.
 */
@Composable
fun PaperInitial(name: String, position: Int, size: Dp, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (InitialRules.tone(position)) {
        SlipTone.Lilac -> colors.tertiaryContainer to colors.onTertiaryContainer
        SlipTone.Tie -> colors.primaryContainer to colors.onPrimaryContainer
        SlipTone.Suit -> colors.inverseSurface to colors.inverseOnSurface
    }
    Box(
        modifier
            .size(size)
            .background(container, Cuts[position.mod(Cuts.size)].shape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            InitialRules.initial(name),
            color = content,
            // The slip keeps its size whatever the font scale, and so must its letter.
            fontSize = with(LocalDensity.current) { (size * LETTER_SCALE).toSp() },
            style = MaterialTheme.typography.titleLarge,
        )
    }
}
