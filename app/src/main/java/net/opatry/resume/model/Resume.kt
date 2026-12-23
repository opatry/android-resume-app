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

package net.opatry.resume.model

/** The resume as the screens show it: no wire names, no nullable dates to parse, sections ready to list. */
data class Resume(
    val profile: Profile?,
    val jobs: List<Job>,
    val projects: List<Project>,
    val skills: List<SkillGroup>,
) {
    /** Nothing to show: no profile and no section. */
    val isEmpty: Boolean
        get() = profile == null && jobs.isEmpty() && projects.isEmpty() && skills.isEmpty()
}

data class Profile(
    val name: String?,
    val label: String?,
    val summary: String?,
    val pictureUrl: String?,
    val websiteUrl: String?,
    /** Only links with both a network and an address. */
    val links: List<ProfileLink>,
    val email: String? = null,
)

data class ProfileLink(
    val network: String,
    val url: String,
)

data class Job(
    val company: String?,
    val position: String?,
    /** Null when the resume gives no date, or one that cannot be read. */
    val period: Period?,
    val summary: String?,
    val highlights: List<String>,
    val websiteUrl: String?,
)

data class Project(
    val name: String?,
    val description: String?,
    val highlights: List<String>,
    /** Null when the resume gives no date, or one that cannot be read. */
    val period: Period?,
    val url: String?,
)

data class SkillGroup(
    val name: String?,
    val keywords: List<String>,
)

/** A span of months. A null [end] means the role or project is still running. */
data class Period(
    val start: MonthYear?,
    val end: MonthYear?,
)

data class MonthYear(
    val year: Int,
    /** 1 to 12, or null when only the year is known. */
    val month: Int?,
)
