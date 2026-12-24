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
import net.opatry.resume.model.Education
import net.opatry.resume.model.Job
import net.opatry.resume.model.Language
import net.opatry.resume.model.Location
import net.opatry.resume.model.MonthYear
import net.opatry.resume.model.Period
import net.opatry.resume.model.Profile
import net.opatry.resume.model.ProfileLink
import net.opatry.resume.model.Project
import net.opatry.resume.model.Resume
import net.opatry.resume.model.SkillGroup
import java.time.DateTimeException
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth

/**
 * The only place that reads wire DTOs. A job or a project with a date that cannot be read is kept without its dates,
 * and [onUnreadableDate] gets the cause.
 */
internal fun JsonResume.toResume(
    ownProjectUrl: OwnProjectUrl,
    onUnreadableDate: (DateTimeException) -> Unit,
): Resume = Resume(
    profile = basics?.toProfile(languages.orEmpty(), interests.orEmpty()),
    jobs = work.orEmpty().map { it.toJob(onUnreadableDate) },
    projects = projects.orEmpty().filterNot { it.linksTo(ownProjectUrl) }.map { it.toProject(onUnreadableDate) },
    skills = skills.orEmpty().map { SkillGroup(name = it.name, keywords = it.keywords.orEmpty()) },
    education = education.orEmpty().map { it.toEducation(onUnreadableDate) },
)

private fun JsonResume.Basics.toProfile(
    languages: List<JsonResume.Language>,
    interests: List<JsonResume.Interest>,
) = Profile(
    name = name,
    label = label,
    summary = summary?.withUnbreakableSpaces(),
    pictureUrl = picture,
    websiteUrl = website,
    email = email,
    links = profiles.orEmpty().mapNotNull { profile ->
        val network = profile.network
        val url = profile.url
        if (network != null && url != null) ProfileLink(network, url) else null
    },
    location = location?.toLocation(),
    languages = languages.mapNotNull { it.toLanguage() },
    interests = interests.flatMap { it.toInterests() },
)

private fun JsonResume.Location.toLocation(): Location? {
    val city = city.orNullIfBlank()
    val countryCode = countryCode.orNullIfBlank()
    return if (city == null && countryCode == null) null else Location(city, countryCode)
}

private fun JsonResume.Language.toLanguage(): Language? =
    language.orNullIfBlank()?.let { Language(name = it, fluency = fluency.orNullIfBlank()) }

/** The keywords say more than the name they are filed under, which only stands for an interest without any. */
private fun JsonResume.Interest.toInterests(): List<String> =
    keywords.orEmpty().ifEmpty { listOfNotNull(name) }

private fun JsonResume.Education.toEducation(onUnreadableDate: (DateTimeException) -> Unit) = Education(
    institution = institution.orNullIfBlank(),
    degree = listOfNotNull(studyType, area).joinToString(" ").orNullIfBlank(),
    period = periodOf(startDate, endDate, onUnreadableDate),
)

/** JSON Resume editors write a field left empty as "". */
private fun String?.orNullIfBlank(): String? = takeUnless { it.isNullOrBlank() }

private val BreakableFrenchSpace = Regex(" (?=[;:?!»])|(?<=«) ")

/** French puts a space before these signs and inside quotes. Resumes are typed with a plain one, where a line can break. */
private fun String.withUnbreakableSpaces(): String = replace(BreakableFrenchSpace, "\u00A0")

private fun JsonResume.Work.toJob(onUnreadableDate: (DateTimeException) -> Unit) = Job(
    company = company,
    position = position,
    period = periodOf(startDate, endDate, onUnreadableDate),
    summary = summary?.withUnbreakableSpaces(),
    highlights = highlights.orEmpty().map { it.withUnbreakableSpaces() },
    websiteUrl = website,
)

private fun JsonResume.Project.linksTo(project: OwnProjectUrl) = url?.trimEnd('/').equals(project.value, ignoreCase = true)

private fun JsonResume.Project.toProject(onUnreadableDate: (DateTimeException) -> Unit) = Project(
    name = name,
    description = description?.withUnbreakableSpaces(),
    highlights = highlights.orEmpty().map { it.withUnbreakableSpaces() },
    period = periodOf(startDate, endDate, onUnreadableDate),
    url = url,
)

/** Both dates or none: an unreadable end alone would pass for a job that is still running. */
private fun periodOf(start: String?, end: String?, onUnreadableDate: (DateTimeException) -> Unit): Period? {
    if (start == null && end == null) return null
    return try {
        Period(start = start?.toMonthYear(), end = end?.toMonthYear())
    } catch (error: DateTimeException) {
        onUnreadableDate(error)
        null
    }
}

/** JSON Resume allows "2025", "2025-03" and "2025-03-17". */
private fun String.toMonthYear(): MonthYear = when (length) {
    4 -> MonthYear(year = Year.parse(this).value, month = null)
    7 -> YearMonth.parse(this).let { MonthYear(year = it.year, month = it.monthValue) }
    else -> LocalDate.parse(this).let { MonthYear(year = it.year, month = it.monthValue) }
}
