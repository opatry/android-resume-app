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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import net.opatry.resume.designsystem.paper.PaperDivider

private val IndicatorHeight = 4.dp

/** Room under the marker for its low end, which the row would cut. */
private val IndicatorLift = 1.dp

/** Half the lean of the slip of `PaperBar`, as the marker is much thinner. To one side then the other: two neighbouring tabs never lean the same way. */
private const val IndicatorTilt = 0.6f

/**
 * Tabs printed on a sheet: the Material tab row, without its container, over a line drawn by hand.
 * For the sections of the app, on the desk, use `PaperBar`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperTabs(
    titles: List<String>,
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    // Rocks from one lean to the other while the marker slides.
    val tilt by animateFloatAsState(
        targetValue = if (selectedIndex % 2 == 0) -IndicatorTilt else IndicatorTilt,
        label = "paper_tabs_tilt",
    )

    SecondaryTabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier,
        containerColor = Color.Transparent,
        contentColor = colors.primary,
        indicator = {
            Box(
                Modifier
                    .tabIndicatorOffset(selectedIndex)
                    .padding(bottom = IndicatorLift)
                    .height(IndicatorHeight)
                    .graphicsLayer { rotationZ = tilt }
                    .background(colors.primary),
            )
        },
        divider = { PaperDivider(position = 0) },
    ) {
        titles.forEachIndexed { index, title ->
            Tab(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                text = { Text(title, style = MaterialTheme.typography.titleMedium) },
                selectedContentColor = colors.primary,
                unselectedContentColor = colors.onSurfaceVariant,
            )
        }
    }
}
