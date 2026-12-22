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

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.opatry.resume.designsystem.icon.withStrokeWidth
import kotlin.math.abs

private const val SlipTilt = -1.2f

/** Light lines on the coloured slip look thinner than dark ones on the desk. */
private const val SELECTED_STROKE = 2.25f
private val FocusBorder = 1.75.dp

data class PaperBarItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * Bottom bar printed on the desk: one coloured slip slides to the selected item.
 * It has no container, so that a detail sheet can cover it. [enabled] is false while one does.
 *
 * @param slipPosition where the slip is, in items from the start; read while drawing, so it can follow a gesture
 */
@Composable
fun PaperBar(
    items: List<PaperBarItem>,
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    slipPosition: () -> Float = { selectedIndex.toFloat() },
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier
            .fillMaxWidth()
            .selectableGroup()
            .drawBehind {
                val itemWidth = size.width / items.size
                val inset = 2.dp.toPx()
                val topLeft = Offset(itemWidth * slipPosition() + inset, 0f)
                val slipSize = Size(itemWidth - inset * 2, size.height)
                val shadow = SheetPose.RestHeight.toPx()
                rotate(SlipTilt, pivot = Offset(topLeft.x + slipSize.width / 2, size.height / 2)) {
                    drawRect(colors.inverseSurface, topLeft + Offset(shadow / 2, shadow), slipSize)
                    drawRect(colors.primary, topLeft, slipSize)
                }
            },
    ) {
        items.forEachIndexed { index, item ->
            val interactions = remember { MutableInteractionSource() }
            val isFocused by interactions.collectIsFocusedAsState()
            // The label takes its colour from the slip itself, so that both always move together.
            val covered = { 1f - ((abs(slipPosition() - index) - 0.25f) / 0.5f).coerceIn(0f, 1f) }
            val color = ColorProducer { lerp(colors.onSurface, colors.onPrimary, covered()) }
            val boldIcon = remember(item.icon) { item.icon.withStrokeWidth(SELECTED_STROKE) }
            Column(
                Modifier
                    .weight(1f)
                    // No ripple: it would show on the tab before the slip gets there.
                    .selectable(
                        selected = index == selectedIndex,
                        interactionSource = interactions,
                        indication = null,
                        enabled = enabled,
                        role = Role.Tab,
                        onClick = { onSelect(index) },
                    )
                    .then(if (isFocused) Modifier.border(FocusBorder, colors.onSurface) else Modifier)
                    .heightIn(min = 58.dp)
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    Icon(rememberVectorPainter(item.icon), tint = color, contentDescription = null)
                    // The heavier lines grow over the regular ones, along with the slip.
                    Icon(
                        rememberVectorPainter(boldIcon),
                        tint = color,
                        contentDescription = null,
                        modifier = Modifier.graphicsLayer { alpha = covered() },
                    )
                }
                BasicText(
                    item.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
