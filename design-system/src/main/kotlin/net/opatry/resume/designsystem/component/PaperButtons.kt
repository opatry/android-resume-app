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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import net.opatry.resume.designsystem.icon.HEAVY_STROKE
import net.opatry.resume.designsystem.icon.withStrokeWidth
import net.opatry.resume.designsystem.theme.ButtonTextStyle
import net.opatry.resume.designsystem.theme.Motion
import kotlin.math.roundToInt

private val MinHeight = 52.dp
private val ShadowX = 3.dp
private val ShadowY = 4.dp

/** How much shorter one side of a button is than the other, as if the strip had been cut by hand. */
private val Cut = 3.dp

/** The main action is lower at its left, the secondary one at its right. */
private val PrimaryShape = cutShape(left = Cut, right = 0.dp)
private val SecondaryShape = cutShape(left = 0.dp, right = Cut)

/** A rectangle whose top edge slants, from [left] under the top at one side to [right] under it at the other. */
private fun cutShape(left: Dp, right: Dp): Shape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path().apply {
            moveTo(0f, with(density) { left.toPx() })
            lineTo(size.width, with(density) { right.toPx() })
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Same thickness as the Lucide icons outside buttons. */
private val BorderWidth = 1.75.dp

/** The movement already shows the press: the ripple is kept for focus and hover only. */
@OptIn(ExperimentalMaterial3Api::class)
private val PaperRipple = RippleConfiguration(
    rippleAlpha = RippleAlpha(
        draggedAlpha = 0f,
        focusedAlpha = 0.2f,
        hoveredAlpha = 0.08f,
        pressedAlpha = 0f,
    ),
)

/**
 * Main action: a strip of paper above its hard shadow, pushed flat onto it while pressed.
 * While [isBusy] it stays pushed down and ignores taps, in full colour: it is working, not disabled.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isBusy: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (isPressed || isBusy) 1f else 0f,
        animationSpec = tween(Motion.PRESS_MS),
        label = "paper_button_press",
    )
    val shadowColor = MaterialTheme.colorScheme.inverseSurface

    CompositionLocalProvider(LocalRippleConfiguration provides PaperRipple) {
        Button(
            onClick = { if (!isBusy) onClick() },
            modifier = modifier
                .semantics { if (isBusy) disabled() }
                .padding(end = ShadowX, bottom = ShadowY)
                .drawBehind {
                    if (enabled) {
                        val outline = PrimaryShape.createOutline(size, layoutDirection, this)
                        translate(ShadowX.toPx(), ShadowY.toPx()) { drawOutline(outline, shadowColor) }
                    }
                }
                .offset { IntOffset((ShadowX.toPx() * press).roundToInt(), (ShadowY.toPx() * press).roundToInt()) }
                .heightIn(min = MinHeight),
            enabled = enabled,
            shape = PrimaryShape,
            elevation = null,
            interactionSource = interactionSource,
            content = { ButtonContent(content) },
        )
    }
}

/** Secondary action: a flat sheet with an inked border. */
@Composable
fun PaperOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = MinHeight),
        enabled = enabled,
        shape = SecondaryShape,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.primary),
        border = BorderStroke(
            width = BorderWidth,
            color = if (enabled) colorScheme.primary else colorScheme.outlineVariant,
        ),
        content = { ButtonContent(content) },
    )
}

@Composable
private fun RowScope.ButtonContent(content: @Composable RowScope.() -> Unit) {
    ProvideTextStyle(ButtonTextStyle) { content() }
}

/** An icon beside the label of a button, drawn heavier to match the weight of that label, which says it all. */
@Composable
fun ButtonIcon(icon: ImageVector, modifier: Modifier = Modifier) {
    val heavyIcon = remember(icon) { icon.withStrokeWidth(HEAVY_STROKE) }
    Icon(heavyIcon, contentDescription = null, modifier.size(24.dp))
}
