package net.opatry.resume.ui.projects

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.model.Project
import net.opatry.resume.ui.preview.PreviewData
import net.opatry.resume.ui.preview.ProjectProvider

@Preview(name = "Projects", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProjectListPreview() {
    MyResumeTheme {
        ProjectList(projects = PreviewData.projects, listState = rememberLazyListState(), onProject = {})
    }
}

@Preview(name = "Project", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProjectDetailPreview(@PreviewParameter(ProjectProvider::class) project: Project) {
    MyResumeTheme {
        ProjectDetail(project = project, position = 0, onBack = {}, onOpenLink = {})
    }
}
