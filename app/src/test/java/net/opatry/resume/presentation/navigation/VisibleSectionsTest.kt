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

package net.opatry.resume.presentation.navigation

import net.opatry.resume.model.Education
import net.opatry.resume.model.Job
import net.opatry.resume.model.Period
import net.opatry.resume.model.Project
import net.opatry.resume.model.Profile
import net.opatry.resume.model.Resume
import net.opatry.resume.model.SkillGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class VisibleSectionsTest {

    @Test
    fun `given a resume with a profile and skills only, when listing its sections, then only profile and skills get a tab`() {
        // Given
        val resume = Resume(
            profile = Profile(name = "Ada", label = null, summary = null, pictureUrl = null, websiteUrl = null, links = emptyList()),
            jobs = emptyList(),
            projects = emptyList(),
            skills = listOf(SkillGroup(name = "Maths", keywords = emptyList())),
        )

        // When
        val sections = resume.visibleSections()

        // Then
        assertEquals(listOf(Route.Profile, Route.Skills), sections)
    }

    @Test
    fun `given a resume without a profile, when listing its sections, then the first section with content is the start tab`() {
        // Given
        val resume = Resume(
            profile = null,
            jobs = listOf(Job(company = "Analytical Engine Co", position = "Engineer", period = Period(null, null), summary = null, highlights = emptyList(), websiteUrl = null)),
            projects = emptyList(),
            skills = emptyList(),
        )

        // When
        val sections = resume.visibleSections()

        // Then
        assertEquals(listOf(Route.Work), sections)
    }


    @Test
    fun `given a resume with every section, when listing its sections, then each one gets a tab in order`() {
        // Given
        val resume = Resume(
            profile = Profile(name = "Ada", label = null, summary = null, pictureUrl = null, websiteUrl = null, links = emptyList()),
            jobs = listOf(Job(company = "Analytical Engine Co", position = null, period = Period(null, null), summary = null, highlights = emptyList(), websiteUrl = null)),
            projects = listOf(Project(name = "Note G", description = null, highlights = emptyList(), period = Period(null, null), url = null)),
            skills = listOf(SkillGroup(name = "Maths", keywords = emptyList())),
        )

        // When
        val sections = resume.visibleSections()

        // Then
        assertEquals(listOf(Route.Profile, Route.Work, Route.Projects, Route.Skills), sections)
    }

    @Test
    fun `given a resume with a degree but no job, when listing its sections, then the work tab is there for it`() {
        // Given
        val resume = Resume(
            profile = null,
            jobs = emptyList(),
            projects = emptyList(),
            skills = emptyList(),
            education = listOf(Education(institution = "Example University", degree = null, period = null)),
        )

        // When
        val sections = resume.visibleSections()

        // Then
        assertEquals(listOf(Route.Work), sections)
    }
}
