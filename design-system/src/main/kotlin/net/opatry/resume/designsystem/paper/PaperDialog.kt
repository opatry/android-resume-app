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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import kotlinx.coroutines.launch
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.theme.Motion

private val MaxWidth = 400.dp
private val WindowMargin = 28.dp

/** Added to the way out, for the corners and the shadow of the tilted sheet to be gone too. */
private val TravelRoom = 40.dp

/** The scrim of the Material bottom sheet, so that a dialog and a modal sheet dim the screen alike. */
private const val SCRIM_ALPHA = 0.32f

/**
 * The [SheetRole.Dialog] sheet: a question that stops the reader, on a small sheet in the middle of the screen.
 * To offer a choice or a list, use a [ModalPaperSheet].
 *
 * @param onConfirm called at once, while the sheet leaves
 * @param onDismiss called when the sheet has gone, whatever the answer: stop composing the dialog there
 * @param dismissLabel the button that answers no; without it the dialog only informs. Back and a tap outside also
 * answer no.
 */
@Composable
fun PaperDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String? = null,
) {
    // Kept across a rotation: a dialog that was already there does not come down again.
    var hasLanded by rememberSaveable { mutableStateOf(false) }
    val landed = remember { Animatable(if (hasLanded) 1f else 0f) }
    var isLeaving by remember { mutableStateOf(false) }
    var travel by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    fun leave(answer: () -> Unit = {}) {
        // Only the first answer counts, the buttons can still be tapped on the way out.
        if (isLeaving) return
        isLeaving = true
        answer()
        scope.launch {
            landed.animateTo(0f, tween(Motion.SHEET_MS))
            onDismiss()
        }
    }

    LaunchedEffect(Unit) {
        landed.animateTo(1f, tween(Motion.SHEET_MS))
        hasLanded = true
    }

    Dialog(
        onDismissRequest = { leave() },
        // The window covers the screen, for the sheet to come from its top edge.
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        PlainWindow()
        val scrim = MaterialTheme.colorScheme.scrim
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind { drawRect(scrim, alpha = SCRIM_ALPHA * landed.value) }
                    .pointerInput(Unit) { detectTapGestures { leave() } },
            )
            PaperDialogSheet(
                title = title,
                text = text,
                confirmLabel = confirmLabel,
                dismissLabel = dismissLabel,
                onConfirm = { leave(onConfirm) },
                onDismiss = { leave() },
                modifier = Modifier
                    .safeDrawingPadding()
                    .padding(WindowMargin)
                    .onGloballyPositioned { travel = it.positionInWindow().y + it.size.height }
                    .graphicsLayer {
                        translationY = -(1f - landed.value) * (travel + TravelRoom.toPx())
                        alpha = if (landed.value == 0f) 0f else 1f
                    },
                pose = { SheetMotion.arrive(SheetRole.Dialog, progress = landed.value, side = 1) },
            )
        }
    }
}

/** What [PaperDialog] shows, without its window. */
@Composable
internal fun PaperDialogSheet(
    title: String,
    text: String,
    confirmLabel: String,
    dismissLabel: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    pose: () -> SheetPose = { SheetMotion.arrive(SheetRole.Dialog, progress = 1f, side = 1) },
) {
    PaperSheet(
        role = SheetRole.Dialog,
        modifier = modifier
            .widthIn(max = MaxWidth)
            .fillMaxWidth()
            .semantics { paneTitle = title },
        pose = pose,
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        ) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            Text(text, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodyLarge)
            FlowRow(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (dismissLabel != null) {
                    PaperOutlinedButton(onClick = onDismiss) { Text(dismissLabel) }
                }
                PaperButton(onClick = onConfirm) { Text(confirmLabel) }
            }
        }
    }
}

/** The sheet and its scrim move by themselves: the window neither dims the screen nor animates. */
@Composable
private fun PlainWindow() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    SideEffect {
        window.setDimAmount(0f)
        window.setWindowAnimations(0)
    }
}
