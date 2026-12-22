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

package net.opatry.resume.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperclipIndicator
import net.opatry.resume.designsystem.paper.PaperSheet
import net.opatry.resume.designsystem.paper.SheetRole
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.presentation.resume.ResumeUiState
import net.opatry.resume.presentation.resume.ResumeViewModel
import org.koin.androidx.compose.koinViewModel

/** Entry point: owns the ViewModel and asks it to load. */
@Composable
fun ResumeScreen(viewModel: ResumeViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadResume()
    }

    ResumeContent(uiState = uiState, onRetry = viewModel::loadResume)
}

@Composable
fun ResumeContent(uiState: ResumeUiState, onRetry: () -> Unit) {
    when (uiState) {
        is ResumeUiState.Ready -> ResumeNavigation(uiState.resume)

        ResumeUiState.Idle, ResumeUiState.Loading -> StatusSheet {
            PaperclipIndicator(
                contentDescription = stringResource(R.string.resume_loading),
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        ResumeUiState.Empty -> StatusSheet {
            StatusMessage(stringResource(R.string.resume_empty))
        }

        is ResumeUiState.Error -> StatusSheet {
            StatusMessage(failureMessage(uiState.failure)) {
                PaperButton(onClick = onRetry) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
    }
}

/** Where a sheet lies: a margin of desk around it, clear of the system bars and, for a section, of the bottom bar. */
@Composable
fun sheetPadding(bottom: Dp? = null): PaddingValues {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = insets.calculateStartPadding(direction) + 14.dp,
        top = insets.calculateTopPadding() + 8.dp,
        end = insets.calculateEndPadding(direction) + 14.dp,
        bottom = bottom ?: (insets.calculateBottomPadding() + 4.dp),
    )
}

/** The single sheet on the desk while there is no resume to show. */
@Composable
private fun StatusSheet(content: @Composable BoxScope.() -> Unit) {
    PaperSheet(
        role = SheetRole.Section,
        modifier = Modifier
            .fillMaxSize()
            .padding(sheetPadding()),
    ) {
        Box(Modifier.fillMaxSize(), content = content)
    }
}

@Composable
private fun failureMessage(failure: ResumeFailure): String = when (failure) {
    ResumeFailure.Network -> stringResource(R.string.error_network)
    is ResumeFailure.Server -> stringResource(R.string.error_server, failure.statusCode)
    ResumeFailure.Unreadable -> stringResource(R.string.error_unreadable)
    ResumeFailure.Unexpected -> stringResource(R.string.error_unexpected)
}

@Composable
private fun StatusMessage(message: String, action: @Composable () -> Unit = {}) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        action()
    }
}
