package net.opatry.resume.ui.work

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.ui.preview.PreviewData

@Preview(name = "Jobs", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JobListPreview() {
    MyResumeTheme {
        JobList(jobs = PreviewData.jobs, listState = rememberLazyListState(), onJob = {})
    }
}

@Preview(name = "Job, with details", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JobDetailPreview() {
    MyResumeTheme {
        JobDetail(job = PreviewData.jobs.first(), position = 0, onBack = {}, onOpenLink = {})
    }
}

@Preview(name = "Job, without details", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JobDetailSparsePreview() {
    MyResumeTheme {
        JobDetail(job = PreviewData.jobs.last(), position = 1, onBack = {}, onOpenLink = {})
    }
}
