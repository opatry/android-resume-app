package net.opatry.resume.ui.credits

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.presentation.credits.CreditsUiState
import net.opatry.resume.ui.preview.PreviewData

internal class CreditsStateProvider : PreviewParameterProvider<CreditsUiState> {
    override val values: Sequence<CreditsUiState> = sequenceOf(
        CreditsUiState.Loading,
        CreditsUiState.Ready(PreviewData.credits),
        // Only libraries without an author: the group has no heading.
        CreditsUiState.Ready(listOf(PreviewData.credits.last())),
        CreditsUiState.Error,
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CreditsContentPreview(@PreviewParameter(CreditsStateProvider::class) uiState: CreditsUiState) {
    MyResumeTheme {
        CreditsContent(uiState = uiState, onBack = {}, onOpenLink = {}, onRetry = {})
    }
}
