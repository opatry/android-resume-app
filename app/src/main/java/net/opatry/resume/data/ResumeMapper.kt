/*
 Copyright 2024 Olivier Patry

 Permission is hereby granted, free of charge, to any person obtaining
 a copy of this software and associated documentation files (the "Software"),
 to deal in the Software without restriction, including without limitation
 the rights to use, copy, modify, merge, publish, distribute, sublicense,
 and/or sell copies of the Software, and to permit persons to whom the Software
 is furnished to do so, subject to the following conditions:

 The above copyright notice and this permission notice shall be included in
 all copies or substantial portions of the Software.

 THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY
 CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT,
 TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE
 OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package net.opatry.resume.data

import net.opatry.json.resume.model.JsonResume
import net.opatry.resume.model.Job
import net.opatry.resume.model.MonthYear
import net.opatry.resume.model.Period
import net.opatry.resume.model.Profile
import net.opatry.resume.model.ProfileLink
import net.opatry.resume.model.Project
import net.opatry.resume.model.Resume
import net.opatry.resume.model.SkillGroup
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth

/** How the resume links to this app: listing it inside itself would be redundant. */
private const val OWN_PROJECT_URL = "https://github.com/opatry/android-resume-app"

/** The only place that reads wire DTOs. */
internal fun JsonResume.toResume(): Resume = Resume(
    profile = basics?.toProfile(),
    jobs = work.orEmpty().map { it.toJob() },
    projects = projects.orEmpty().filterNot { it.isThisApp() }.map { it.toProject() },
    skills = skills.orEmpty().map { SkillGroup(name = it.name, keywords = it.keywords.orEmpty()) },
)

private fun JsonResume.Basics.toProfile() = Profile(
    name = name,
    label = label,
    summary = summary,
    pictureUrl = picture,
    websiteUrl = website,
    email = email,
    links = profiles.orEmpty().mapNotNull { profile ->
        val network = profile.network
        val url = profile.url
        if (network != null && url != null) ProfileLink(network, url) else null
    },
)

private fun JsonResume.Work.toJob() = Job(
    company = company,
    position = position,
    period = Period(start = startDate?.toMonthYear(), end = endDate?.toMonthYear()),
    summary = summary,
    highlights = highlights.orEmpty(),
    websiteUrl = website,
)

private fun JsonResume.Project.isThisApp() = url?.trimEnd('/').equals(OWN_PROJECT_URL, ignoreCase = true)

private fun JsonResume.Project.toProject() = Project(
    name = name,
    description = description,
    highlights = highlights.orEmpty(),
    period = Period(start = startDate?.toMonthYear(), end = endDate?.toMonthYear()),
    url = url,
)

/** JSON Resume allows "2025", "2025-03" and "2025-03-17". Anything else fails the whole document. */
private fun String.toMonthYear(): MonthYear = when (length) {
    4 -> MonthYear(year = Year.parse(this).value, month = null)
    7 -> YearMonth.parse(this).let { MonthYear(year = it.year, month = it.monthValue) }
    else -> LocalDate.parse(this).let { MonthYear(year = it.year, month = it.monthValue) }
}
