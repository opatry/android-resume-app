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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** Room around the sheet: the Material container clips what the tilt and the shadow draw outside of it. */
private val TiltRoom = 20.dp

/**
 * The [SheetRole.Modal] sheet: a Material bottom sheet, for its drag, scrim and back handling, that holds a tilted
 * sheet of paper. The folded corner takes the place of the drag handle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalPaperSheet(
    onDismiss: () -> Unit,
    dismissLabel: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val windowInfo = LocalWindowInfo.current
    var hiddenPart by remember { mutableFloatStateOf(1f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = state,
        shape = RectangleShape,
        containerColor = Color.Transparent,
        dragHandle = null,
        contentWindowInsets = { WindowInsets() },
    ) {
        PaperSheet(
            role = SheetRole.Modal,
            dismissLabel = dismissLabel,
            onDismiss = { scope.launch { state.hide() }.invokeOnCompletion { if (!state.isVisible) onDismiss() } },
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { sheet ->
                    val shown = windowInfo.containerSize.height - sheet.positionInWindow().y
                    hiddenPart = (1f - shown / sheet.size.height).coerceIn(0f, 1f)
                }
                .padding(start = 10.dp, top = TiltRoom, end = 10.dp),
            // The sheet turns level as it comes up: its angle follows how much of it is still out of sight.
            pose = { SheetMotion.leave(SheetRole.Modal, progress = hiddenPart, side = 1) },
            bleed = TiltRoom,
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 22.dp)
                    .navigationBarsPadding(),
                content = content,
            )
        }
    }
}
