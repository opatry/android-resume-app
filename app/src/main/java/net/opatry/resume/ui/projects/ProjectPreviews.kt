package net.opatry.resume.ui.projects

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.ui.preview.PreviewData

@Preview(name = "Projects", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProjectListPreview() {
    MyResumeTheme {
        ProjectList(projects = PreviewData.projects, listState = rememberLazyListState(), onProject = {})
    }
}

@Preview(name = "Project, with details", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProjectDetailPreview() {
    MyResumeTheme {
        ProjectDetail(project = PreviewData.projects.first(), position = 0, onBack = {}, onOpenLink = {})
    }
}

@Preview(name = "Project, without details", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProjectDetailSparsePreview() {
    MyResumeTheme {
        ProjectDetail(project = PreviewData.projects.last(), position = 1, onBack = {}, onOpenLink = {})
    }
}
