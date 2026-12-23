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

package net.opatry.resume.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import net.opatry.resume.designsystem.R
import net.opatry.resume.designsystem.theme.Motion
import net.opatry.resume.designsystem.theme.SlipShadow

private const val SlipTilt = -0.6f
private val ShadowX = 1.5.dp
private val ShadowY = 3.dp

// Uneven on purpose: edges that line up with those of the sheet would make the slip part of it.
private val StartInset = 6.dp
private val EndInset = 30.dp

/** What [PaperSnackbarHost] shows: the icon and the action are both optional. */
private data class PaperSnackbarVisuals(
    override val message: String,
    val icon: ImageVector?,
    override val actionLabel: String?,
    override val duration: SnackbarDuration,
) : SnackbarVisuals {
    override val withDismissAction: Boolean get() = false
}

/** Shows a slip, after the ones already waiting, and suspends until it has gone. */
suspend fun SnackbarHostState.showPaperSnackbar(
    message: String,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    duration: SnackbarDuration = if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Long,
): SnackbarResult = showSnackbar(PaperSnackbarVisuals(message, icon, actionLabel, duration))

/** A dark slip of paper above its hard shadow, laid slightly askew: the Material snackbar in paper. */
@Composable
fun PaperSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val isActionOnNewLine = SnackbarRules.isActionOnNewLine(actionLabel, LocalDensity.current.fontScale)

    Snackbar(
        modifier = modifier
            .graphicsLayer { rotationZ = SlipTilt }
            .drawBehind { drawRect(SlipShadow, Offset(ShadowX.toPx(), ShadowY.toPx()), size) }
            // Cuts off the soft shadow of Material, which has no setting; ours is drawn before the clip.
            .clipToBounds(),
        action = actionLabel?.let { label ->
            {
                TextButton(
                    onClick = onAction,
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.inversePrimary),
                ) {
                    Text(label)
                }
            }
        },
        actionOnNewLine = isActionOnNewLine,
        shape = RectangleShape,
        containerColor = colors.inverseSurface,
        contentColor = colors.inverseOnSurface,
    ) {
        Row(
            // Above an action on its own line, Material leaves a large font against the top edge.
            modifier = Modifier.padding(top = if (isActionOnNewLine) 8.dp else 0.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null)
            }
            Text(message)
        }
    }
}

/**
 * Stands in for the Material `SnackbarHost`, which can only fade and grow: the slip slides up from the bottom edge
 * of the window and leaves the same way. [hostState] keeps the queue. Place it where the slip rests.
 */
@Composable
fun PaperSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    val current = hostState.currentSnackbarData
    // Outlives `current` while the slip leaves.
    var shown by remember { mutableStateOf<SnackbarData?>(null) }
    val landed = remember { Animatable(0f) }
    var travel by remember { mutableFloatStateOf(0f) }
    val windowInfo = LocalWindowInfo.current
    val accessibilityManager = LocalAccessibilityManager.current
    val paneTitle = stringResource(R.string.snackbar_pane_title)

    LaunchedEffect(current) {
        if (shown != current) {
            if (landed.value > 0f) landed.animateTo(0f, tween(Motion.SLIP_MS))
            shown = current
        }
        if (current != null) landed.animateTo(1f, tween(Motion.SLIP_MS))
    }
    LaunchedEffect(current) {
        if (current != null) {
            val visuals = current.visuals
            val millis = SnackbarRules.millis(visuals.duration)
            delay(
                accessibilityManager?.calculateRecommendedTimeoutMillis(
                    originalTimeoutMillis = millis,
                    containsIcons = (visuals as? PaperSnackbarVisuals)?.icon != null,
                    containsText = true,
                    containsControls = visuals.actionLabel != null,
                ) ?: millis,
            )
            current.dismiss()
        }
    }

    Box(
        modifier
            .fillMaxWidth()
            .onGloballyPositioned { travel = windowInfo.containerSize.height - it.positionInWindow().y },
        contentAlignment = Alignment.Center,
    ) {
        shown?.let { data ->
            PaperSnackbar(
                message = data.visuals.message,
                modifier = Modifier
                    .graphicsLayer {
                        translationY = (1f - landed.value) * travel
                        alpha = if (landed.value == 0f) 0f else 1f
                    }
                    .padding(start = StartInset, top = ShadowY, end = EndInset, bottom = ShadowY)
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                        this.paneTitle = paneTitle
                        dismiss {
                            data.dismiss()
                            true
                        }
                    },
                icon = (data.visuals as? PaperSnackbarVisuals)?.icon,
                actionLabel = data.visuals.actionLabel,
                onAction = data::performAction,
            )
        }
    }
}
