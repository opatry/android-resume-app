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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import net.opatry.resume.designsystem.theme.PaperShadow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val FoldSize = 34.dp
private val FoldTouchTarget = 52.dp

/**
 * A sheet of paper with a hard shadow, and a folded corner when it can be dismissed.
 *
 * @param role decides whether the corner is folded
 * @param dismissLabel name of the folded corner for screen readers
 * @param pose read while drawing, so a movement does not recompose the content
 * @param cover how much another sheet covers this one, from 0 to 1: a covered sheet takes the tint of the pile
 * @param bleed paper drawn below the bottom edge, for a tilted sheet that must not show a gap there
 */
@Composable
fun PaperSheet(
    role: SheetRole,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    onDismiss: () -> Unit = {},
    pose: () -> SheetPose = { SheetPose.Rest },
    cover: () -> Float = { 0f },
    bleed: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fold = if (role.isDismissible) FoldSize else 0.dp

    Box(
        modifier
            .graphicsLayer { place(pose()) }
            .drawBehind {
                drawPaper(
                    pose = pose(),
                    fold = fold,
                    bleed = bleed,
                    paper = lerp(colors.surface, colors.surfaceContainerHighest, cover()),
                    edge = colors.outlineVariant,
                )
            }
            // What lies below the sheet must not receive its touches.
            .pointerInput(Unit) {},
    ) {
        Box(if (role.isDismissible) Modifier.clip(FoldedShape) else Modifier, content = content)
        if (role.isDismissible) {
            Canvas(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(FoldTouchTarget)
                    .clickable(role = Role.Button, onClick = onDismiss)
                    .semantics { dismissLabel?.let { contentDescription = it } },
            ) {
                val foldPx = fold.toPx()
                val flap = Path().apply {
                    moveTo(size.width - foldPx, 0f)
                    lineTo(size.width, foldPx)
                    lineTo(size.width - foldPx, foldPx)
                    close()
                }
                drawPath(flap, colors.outlineVariant)
            }
        }
    }
}

/** A blank covered sheet, only there to be seen around or through the sheets above it. */
@Composable
internal fun BlankSheet(
    modifier: Modifier = Modifier,
    pose: SheetPose = SheetPose.Rest,
    isVisible: () -> Boolean = { true },
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .graphicsLayer { place(pose) }
            .drawBehind {
                if (isVisible()) {
                    drawPaper(pose, 0.dp, 0.dp, colors.surfaceContainerHighest, colors.outlineVariant)
                }
            },
    )
}

private fun GraphicsLayerScope.place(pose: SheetPose) {
    // A swing turns around the middle of the bottom edge: the same as turning around the centre, then moving it.
    val swing = pose.swing * PI.toFloat() / 180f
    translationX = pose.x * size.width + size.height / 2 * sin(swing)
    translationY = pose.y * size.height + size.height / 2 * (1f - cos(swing))
    rotationZ = pose.rotation + pose.swing
}

private object FoldedShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(sheetPath(size, with(density) { FoldSize.toPx() }))
}

private fun sheetPath(size: Size, fold: Float) = Path().apply {
    lineTo(size.width - fold, 0f)
    lineTo(size.width, fold)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

private fun DrawScope.drawPaper(
    pose: SheetPose,
    fold: Dp,
    bleed: Dp,
    paper: Color,
    edge: Color,
) {
    val outline = sheetPath(size.copy(height = size.height + bleed.toPx()), fold.toPx())
    // The light does not turn with the sheet: undo the rotation, so that the shadow always falls down and right.
    val angle = -(pose.rotation + pose.swing) * PI.toFloat() / 180f
    val x = pose.height.toPx() / 2
    val y = pose.height.toPx()
    translate(left = x * cos(angle) - y * sin(angle), top = x * sin(angle) + y * cos(angle)) {
        drawPath(outline, PaperShadow)
    }
    drawPath(outline, paper)
    // The cut edge keeps white paper readable on white paper, where no shadow falls.
    drawPath(outline, edge, style = Stroke(1.dp.toPx()))
}
