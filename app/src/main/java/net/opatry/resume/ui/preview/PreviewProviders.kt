package net.opatry.resume.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import net.opatry.resume.model.AppLanguage
import net.opatry.resume.model.Job
import net.opatry.resume.model.Profile
import net.opatry.resume.model.Project
import net.opatry.resume.model.Resume

/** The resumes a reader can meet: each variant drops or adds one part that changes the layout. */
internal class ResumeProvider : PreviewParameterProvider<Resume> {
    override val values: Sequence<Resume> = sequenceOf(
        PreviewData.resume,
        PreviewData.resume.copy(profile = PreviewData.profileWithPicture),
        PreviewData.resume.copy(profile = MinimalProfile),
        // No jobs: the work tab only has the education.
        PreviewData.resume.copy(jobs = emptyList()),
        // Neither jobs nor education: the work tab is not there.
        PreviewData.resume.copy(jobs = emptyList(), education = emptyList()),
        // No profile: the first visible section is the first tab.
        PreviewData.resume.copy(profile = null),
        // One section only: no bottom bar.
        Resume(profile = null, jobs = emptyList(), projects = emptyList(), skills = PreviewData.skills),
    )
}

internal class ProfileProvider : PreviewParameterProvider<Profile> {
    override val values: Sequence<Profile> = sequenceOf(
        PreviewData.profile,
        PreviewData.profileWithPicture,
        MinimalProfile,
    )
}

internal class JobProvider : PreviewParameterProvider<Job> {
    override val values: Sequence<Job> = sequenceOf(
        PreviewData.jobs.first(),
        PreviewData.jobs.last(),
        // Nothing known but the job itself: the untitled fallback.
        Job(company = null, position = null, period = null, summary = null, highlights = emptyList(), websiteUrl = null),
    )
}

internal class ProjectProvider : PreviewParameterProvider<Project> {
    override val values: Sequence<Project> = sequenceOf(
        PreviewData.projects.first(),
        PreviewData.projects.first().copy(period = null, url = null),
        PreviewData.projects.last(),
    )
}

/** Languages the reader can pick from, with the system choice; null when the system cannot keep one. */
internal class AppLanguageProvider : PreviewParameterProvider<AppLanguage?> {
    override val values: Sequence<AppLanguage?> = sequenceOf(null) + AppLanguage.entries.asSequence()
}

private val MinimalProfile = Profile(
    name = null,
    label = null,
    summary = null,
    pictureUrl = null,
    websiteUrl = null,
    links = emptyList(),
    email = null,
)
