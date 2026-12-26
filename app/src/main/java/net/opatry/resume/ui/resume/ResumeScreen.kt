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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperSnackbarHost
import net.opatry.resume.designsystem.component.PaperclipIndicator
import net.opatry.resume.designsystem.component.StatusMessage
import net.opatry.resume.designsystem.paper.PaperDialog
import net.opatry.resume.designsystem.component.showPaperSnackbar
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.paper.PaperPile
import net.opatry.resume.designsystem.paper.PaperSheet
import net.opatry.resume.designsystem.paper.SheetRole
import net.opatry.resume.designsystem.theme.Motion
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.presentation.navigation.Route
import net.opatry.resume.presentation.resume.ResumeUiState
import net.opatry.resume.presentation.resume.ResumeViewModel
import net.opatry.resume.presentation.update.AppUpdateController
import net.opatry.resume.presentation.update.AppUpdateUiState
import net.opatry.resume.ui.profile.ProfileReveal
import net.opatry.resume.ui.profile.ProfileSkeleton
import net.opatry.resume.ui.update.AppUpdateEffects
import org.koin.compose.koinInject
import org.koin.androidx.compose.koinViewModel
import java.util.Locale

/** Entry point: owns the ViewModel and asks it to load. */
@Composable
fun ResumeScreen(
    viewModel: ResumeViewModel = koinViewModel(),
    updateController: AppUpdateController = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val updateState by updateController.state.collectAsStateWithLifecycle()
    val isEnglishNoticeShown by viewModel.isEnglishNoticeShown.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadResume()
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    // Runs for a shown resume too: a saved copy marked as not up to date is refreshed when the connection is back.
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.retryWhenBackOnline() }
    }

    AppUpdateEffects(updateController)
    ResumeContent(
        uiState = uiState,
        onRetry = viewModel::loadResume,
        updateState = updateState,
        onRestartUpdate = updateController::restartToUpdate,
    )

    val isEnglish = LocalConfiguration.current.locales[0].language == Locale.ENGLISH.language
    LaunchedEffect(Unit) {
        viewModel.loadEnglishNotice(isEnglish)
    }

    if (isEnglishNoticeShown) {
        PaperDialog(
            title = stringResource(R.string.english_notice_title),
            text = stringResource(R.string.english_notice_text),
            confirmLabel = stringResource(R.string.english_notice_ok),
            onConfirm = {},
            onDismiss = viewModel::dismissEnglishNotice,
        )
    }
}

@Composable
fun ResumeContent(
    uiState: ResumeUiState,
    onRetry: () -> Unit,
    updateState: AppUpdateUiState = AppUpdateUiState.Idle,
    onRestartUpdate: () -> Unit = {},
) {
    // A resume that is already there when the screen opens, as after a rotation, does not make an entrance.
    val reveal = remember { ProfileReveal(isDone = uiState is ResumeUiState.Ready) }
    var barHeight by remember { mutableStateOf(84.dp) }
    val message = uiState.takeIf { it is ResumeUiState.Error || it is ResumeUiState.Empty }
    val snackbars = remember { SnackbarHostState() }
    val staleFailure = (uiState as? ResumeUiState.Ready)?.staleFailure
    val staleText = staleFailure?.let { staleMessage(it) }

    // Each time the saved resume turns out not to be up to date: a quick note with its reason, nothing to tap.
    LaunchedEffect(staleFailure) {
        if (staleFailure != null && staleText != null) {
            snackbars.showPaperSnackbar(staleText, icon = staleFailure.icon)
        }
    }

    // A flexible update that has downloaded: a note with a way to restart. It leaves on its own, not to hold back the
    // other notes, and comes back each time the app is resumed until the update is installed.
    val updateMessage = stringResource(R.string.update_downloaded)
    val restartLabel = stringResource(R.string.update_restart)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(updateState, lifecycle) {
        if (updateState == AppUpdateUiState.Downloaded) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                val result =
                    snackbars.showPaperSnackbar(updateMessage, icon = LucideIcons.PackageCheck, actionLabel = restartLabel)
                if (result == SnackbarResult.ActionPerformed) onRestartUpdate()
            }
        }
    }

    LaunchedEffect(uiState is ResumeUiState.Ready, message != null) {
        when {
            uiState is ResumeUiState.Ready -> reveal.showResume()
            message != null -> reveal.hideBlank()
            else -> reveal.showBlank()
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (uiState is ResumeUiState.Ready) {
            ResumeNavigation(uiState.resume, reveal, barHeight, onBarHeight = { barHeight = it })
        } else {
            BlankDesk(barHeight, onBarHeight = { barHeight = it })
        }

        // What lies on the first sheet until the resume is there. The sheet itself never fades, only what is on it.
        AnimatedContent(
            targetState = message,
            transitionSpec = {
                fadeIn(tween(Motion.STATE_FADE_MS)) togetherWith fadeOut(tween(Motion.STATE_FADE_MS)) using null
            },
            contentKey = { it?.let { message -> message::class } },
            label = "resume_state",
        ) { shown ->
            Box(Modifier.fillMaxSize().padding(sheetPadding(bottom = barHeight))) {
                when (shown) {
                    is ResumeUiState.Error -> FailureMessage(shown, onRetry)
                    ResumeUiState.Empty -> StatusMessage(LucideIcons.FileX, stringResource(R.string.resume_empty))
                    else -> if (!reveal.isDone) BlankResume(uiState, reveal)
                }
            }
        }

        // Above the bottom bar, where the sheet's own content ends.
        PaperSnackbarHost(snackbars, Modifier.align(Alignment.BottomCenter).padding(bottom = barHeight))
    }
}

@Composable
private fun BlankResume(uiState: ResumeUiState, reveal: ProfileReveal) {
    val profile = (uiState as? ResumeUiState.Ready)?.resume?.profile
    val loading = stringResource(R.string.resume_loading)
    ProfileSkeleton(
        reveal,
        isPictureShown = profile?.pictureUrl != null,
        modifier = if (uiState is ResumeUiState.Ready) {
            Modifier
        } else {
            Modifier
                .progressSemantics()
                .semantics { contentDescription = loading }
        },
    )
}

/** A blank sheet on its pile, with room for the bottom bar, so that nothing moves when the resume arrives. */
@Composable
private fun BlankDesk(barHeight: Dp, onBarHeight: (Dp) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        // Only there to be measured.
        ResumeBar(
            sections = listOf(Route.Profile),
            selected = Route.Profile,
            onHeight = onBarHeight,
            modifier = Modifier
                .graphicsLayer { alpha = 0f }
                .clearAndSetSemantics {},
            enabled = false,
        )
        PaperPile(sheetPadding(bottom = barHeight))
        PaperSheet(
            role = SheetRole.Section,
            modifier = Modifier
                .fillMaxSize()
                .padding(sheetPadding(bottom = barHeight)),
        ) {
            Box(Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun FailureMessage(error: ResumeUiState.Error, onRetry: () -> Unit) {
    StatusMessage(error.failure.icon, failureMessage(error.failure)) {
        PaperButton(onClick = onRetry, isBusy = error.isRetrying) {
            // Both labels are laid out, so that the button keeps its width.
            Box(contentAlignment = Alignment.Center) {
                FadingLabel(isVisible = !error.isRetrying) { Text(stringResource(R.string.retry)) }
                FadingLabel(isVisible = error.isRetrying) {
                    PaperclipIndicator(contentDescription = null, size = 24.dp, strokeWidth = 1.75.dp)
                    Text(stringResource(R.string.retrying))
                }
            }
        }
    }
}

@Composable
private fun FadingLabel(isVisible: Boolean, content: @Composable RowScope.() -> Unit) {
    val visibility by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(Motion.STATE_FADE_MS),
        label = "retry_label",
    )
    Row(
        Modifier
            .graphicsLayer { alpha = visibility }
            .then(if (isVisible) Modifier else Modifier.clearAndSetSemantics {}),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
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

@Composable
private fun staleMessage(failure: ResumeFailure): String = when (failure) {
    ResumeFailure.Network -> stringResource(R.string.stale_network)
    is ResumeFailure.Server -> stringResource(R.string.stale_server, failure.statusCode)
    ResumeFailure.Unreadable -> stringResource(R.string.stale_unreadable)
    ResumeFailure.Unexpected -> stringResource(R.string.stale_unexpected)
}

@Composable
private fun failureMessage(failure: ResumeFailure): String = when (failure) {
    ResumeFailure.Network -> stringResource(R.string.error_network)
    is ResumeFailure.Server -> stringResource(R.string.error_server, failure.statusCode)
    ResumeFailure.Unreadable -> stringResource(R.string.error_unreadable)
    ResumeFailure.Unexpected -> stringResource(R.string.error_unexpected)
}

private val ResumeFailure.icon: ImageVector
    get() = when (this) {
        ResumeFailure.Network -> LucideIcons.GlobeOff
        is ResumeFailure.Server -> LucideIcons.ServerCrash
        ResumeFailure.Unreadable -> LucideIcons.FileWarning
        ResumeFailure.Unexpected -> LucideIcons.Bug
    }
