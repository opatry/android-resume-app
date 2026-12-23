package net.opatry.resume.ui.resume

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.runtime.Composable
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.presentation.resume.ResumeUiState
import net.opatry.resume.ui.preview.PreviewData

internal class ResumeStateProvider : PreviewParameterProvider<ResumeUiState> {
    override val values: Sequence<ResumeUiState> = sequenceOf(
        ResumeUiState.Idle,
        ResumeUiState.Loading,
        ResumeUiState.Ready(PreviewData.resume),
        ResumeUiState.Ready(PreviewData.resume, staleFailure = ResumeFailure.Network),
        ResumeUiState.Empty,
        ResumeUiState.Error(ResumeFailure.Network),
        ResumeUiState.Error(ResumeFailure.Server(statusCode = 503)),
        ResumeUiState.Error(ResumeFailure.Unreadable),
        ResumeUiState.Error(ResumeFailure.Unexpected),
        ResumeUiState.Error(ResumeFailure.Network, isRetrying = true),
    )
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
private fun ResumeContentLargeFontPreview() {
    MyResumeTheme {
        ResumeContent(uiState = ResumeUiState.Ready(PreviewData.resume), onRetry = {})
    }
}

@Preview(name = "Phone, landscape", showBackground = true, widthDp = 844, heightDp = 390)
@Composable
private fun ResumeContentLandscapePreview() {
    MyResumeTheme {
        ResumeContent(uiState = ResumeUiState.Ready(PreviewData.resume), onRetry = {})
    }
}
