package net.opatry.resume.ui.preview

import net.opatry.resume.model.CreditGroup
import net.opatry.resume.model.Education
import net.opatry.resume.model.Job
import net.opatry.resume.model.Language
import net.opatry.resume.model.Location
import net.opatry.resume.model.MonthYear
import net.opatry.resume.model.OpenSourceLibrary
import net.opatry.resume.model.Period
import net.opatry.resume.model.Profile
import net.opatry.resume.model.ProfileLink
import net.opatry.resume.model.Project
import net.opatry.resume.model.Resume
import net.opatry.resume.model.SkillGroup

/** Fictional fixtures shared by the previews: no real person, company or project. */
internal object PreviewData {
    val profile = Profile(
        name = "Jane Example",
        label = "Software engineer",
        summary = "Builds small, dependable tools for people who work with data. Likes plain interfaces and long-lived code.",
        pictureUrl = null,
        websiteUrl = "https://example.com",
        links = listOf(ProfileLink(network = "GitHub", url = "https://github.com/example")),
        email = "jane@example.com",
        location = Location(city = "Springfield", countryCode = "FR"),
        languages = listOf(Language("French", fluency = null), Language("English", fluency = "Fluent")),
        interests = listOf("Reading", "Football", "Badminton", "Running"),
    )

    val profileWithPicture = profile.copy(pictureUrl = "https://example.com/picture.jpg")

    val jobs = listOf(
        Job(
            company = "Acme Analytics",
            position = "Senior engineer",
            period = Period(start = MonthYear(2021, 3), end = null),
            summary = "Leads the mobile team behind the reporting app.",
            highlights = listOf("Cut cold start time by half", "Mentored four engineers"),
            websiteUrl = "https://acme.example.com",
        ),
        Job(
            company = "Northwind Studio",
            position = "Developer",
            period = Period(start = MonthYear(2017, 1), end = MonthYear(2021, 2)),
            summary = null,
            highlights = emptyList(),
            websiteUrl = null,
        ),
    )

    val projects = listOf(
        Project(
            name = "Pocket Ledger",
            description = "An offline-first expense tracker.",
            highlights = listOf("Works without network", "Exports to CSV"),
            period = Period(start = MonthYear(2019, 6), end = MonthYear(2020, 1)),
            url = "https://example.com/pocket-ledger",
        ),
        Project(
            name = null,
            description = null,
            highlights = emptyList(),
            period = null,
            url = null,
        ),
    )

    val skills = listOf(
        SkillGroup(name = "Languages", keywords = listOf("Kotlin", "Swift", "SQL")),
        SkillGroup(name = "Practices", keywords = listOf("Code review", "Continuous delivery")),
    )

    val education = listOf(
        Education(
            institution = "Example University",
            degree = "Master Software Architecture",
            period = Period(start = MonthYear(2007, 9), end = MonthYear(2009, 6)),
        ),
        // Nothing known but the degree itself: the untitled fallback.
        Education(institution = null, degree = null, period = null),
    )

    val resume = Resume(profile = profile, jobs = jobs, projects = projects, skills = skills, education = education)

    val credits = listOf(
        CreditGroup(
            provider = "Example Labs",
            libraries = listOf(
                OpenSourceLibrary(
                    name = "example-core",
                    version = "1.2.3",
                    provider = "Example Labs",
                    website = "https://example.com/core",
                    licenses = listOf("Apache-2.0"),
                ),
            ),
        ),
        CreditGroup(
            provider = null,
            libraries = listOf(
                OpenSourceLibrary(
                    name = "sample-font",
                    version = null,
                    provider = null,
                    website = null,
                    licenses = listOf("OFL-1.1"),
                ),
            ),
        ),
    )
}
