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

package net.opatry.resume.ui.resume

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.paper.PaperBar
import net.opatry.resume.designsystem.paper.PaperBarItem
import net.opatry.resume.presentation.navigation.Route

private val Route.Section.label: Int
    get() = when (this) {
        Route.Profile -> R.string.section_profile
        Route.Work -> R.string.section_work
        Route.Projects -> R.string.section_projects
        Route.Skills -> R.string.section_skills
    }

private val Route.Section.icon: ImageVector
    get() = when (this) {
        Route.Profile -> LucideIcons.IdCard
        Route.Work -> LucideIcons.Route
        Route.Projects -> LucideIcons.FolderOpen
        Route.Skills -> LucideIcons.Shapes
    }

/**
 * The bottom bar where it lies on the desk. [onHeight] gives the room it takes, system bars included.
 */
@Composable
internal fun BoxScope.ResumeBar(
    sections: List<Route.Section>,
    selected: Route.Section,
    onHeight: (Dp) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSelect: (Route.Section) -> Unit = {},
    slipPosition: () -> Float = { sections.indexOf(selected).toFloat() },
) {
    val density = LocalDensity.current
    PaperBar(
        items = sections.map { PaperBarItem(stringResource(it.label), it.icon) },
        selectedIndex = sections.indexOf(selected),
        onSelect = { onSelect(sections[it]) },
        modifier = modifier
            .align(Alignment.BottomCenter)
            .onSizeChanged { onHeight(with(density) { it.height.toDp() }) }
            .windowInsetsPadding(
                WindowInsets.navigationBars.union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            )
            .padding(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 6.dp),
        enabled = enabled,
        slipPosition = slipPosition,
    )
}
