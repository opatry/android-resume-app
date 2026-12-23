package net.opatry.resume.ui.resume

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.model.Resume
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.presentation.resume.ResumeUiState
import net.opatry.resume.ui.preview.PreviewData
import net.opatry.resume.ui.preview.ResumeProvider

internal class ResumeStateProvider : PreviewParameterProvider<ResumeUiState> {
    override val values: Sequence<ResumeUiState> = sequenceOf(
        ResumeUiState.Idle,
        ResumeUiState.Loading,
        ResumeUiState.Empty,
        ResumeUiState.Error(ResumeFailure.Network),
        ResumeUiState.Error(ResumeFailure.Server(statusCode = 503)),
        ResumeUiState.Error(ResumeFailure.Unreadable),
        ResumeUiState.Error(ResumeFailure.Unexpected),
        ResumeUiState.Error(ResumeFailure.Network, isRetrying = true),
        ResumeUiState.Ready(PreviewData.resume, staleFailure = ResumeFailure.Network),
    ) + ReadyResumes.values
}

/** Each resume variant on screen, as a Ready state. */
private object ReadyResumes : PreviewParameterProvider<ResumeUiState> {
    override val values: Sequence<ResumeUiState> = ResumeProvider().values.map { ResumeUiState.Ready(it) }
}

@Preview(name = "Phone", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ResumeContentPreview(@PreviewParameter(ResumeStateProvider::class) uiState: ResumeUiState) {
    MyResumeTheme {
        ResumeContent(uiState = uiState, onRetry = {})
    }
}

@Preview(name = "Phone, largest font", showBackground = true, widthDp = 390, heightDp = 844, fontScale = 2f)
@Composable
private fun ResumeContentLargeFontPreview(@PreviewParameter(ResumeProvider::class) resume: Resume) {
    MyResumeTheme {
        ResumeContent(uiState = ResumeUiState.Ready(resume), onRetry = {})
    }
}

@Preview(name = "Phone, landscape", showBackground = true, widthDp = 844, heightDp = 390)
@Composable
private fun ResumeContentLandscapePreview(@PreviewParameter(ResumeProvider::class) resume: Resume) {
    MyResumeTheme {
        ResumeContent(uiState = ResumeUiState.Ready(resume), onRetry = {})
    }
}
