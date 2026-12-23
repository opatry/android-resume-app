package net.opatry.resume.ui.about

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.model.AppLanguage
import net.opatry.resume.ui.preview.AppLanguageProvider

@Preview(name = "About, language", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AboutDetailPreview(@PreviewParameter(AppLanguageProvider::class) language: AppLanguage?) {
    MyResumeTheme {
        AboutDetail(
            email = "jane@example.com",
            language = language,
            onBack = {},
            onOpenLink = {},
            onLanguageSelected = {},
            onCredits = {},
            onDeveloper = {},
        )
    }
}

@Preview(name = "About, without developer tools", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AboutDetailReleasePreview() {
    MyResumeTheme {
        AboutDetail(
            email = "jane@example.com",
            language = AppLanguage.FollowSystem,
            onBack = {},
            onOpenLink = {},
            onLanguageSelected = {},
            onCredits = {},
            onDeveloper = null,
        )
    }
}
