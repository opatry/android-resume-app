package net.opatry.resume.ui.work

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.model.Job
import net.opatry.resume.ui.preview.JobProvider
import net.opatry.resume.ui.preview.PreviewData

@Preview(name = "Jobs", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JobListPreview() {
    MyResumeTheme {
        JobList(jobs = PreviewData.jobs, education = PreviewData.education, listState = rememberLazyListState(), onJob = {})
    }
}

@Preview(name = "Job", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JobDetailPreview(@PreviewParameter(JobProvider::class) job: Job) {
    MyResumeTheme {
        JobDetail(job = job, position = 0, onBack = {}, onOpenLink = {})
    }
}
