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

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeTest {

    private val nothing = Resume(profile = null, jobs = emptyList(), projects = emptyList(), skills = emptyList())

    @Test
    fun `given no profile and no section, when checking the resume, then there is nothing to show`() {
        // Given
        val resume = nothing

        // When
        val empty = resume.isEmpty

        // Then
        assertTrue(empty)
    }

    @Test
    fun `given only a profile, when checking the resume, then there is something to show`() {
        // Given
        val resume = nothing.copy(profile = Profile(name = "Ada", label = null, summary = null, pictureUrl = null, websiteUrl = null, links = emptyList()))

        // When
        val empty = resume.isEmpty

        // Then
        assertFalse(empty)
    }

    @Test
    fun `given only a job, when checking the resume, then there is something to show`() {
        // Given
        val resume = nothing.copy(jobs = listOf(Job(company = "Analytical Engine Co", position = null, period = Period(null, null), summary = null, highlights = emptyList(), websiteUrl = null)))

        // When
        val empty = resume.isEmpty

        // Then
        assertFalse(empty)
    }

    @Test
    fun `given only a project, when checking the resume, then there is something to show`() {
        // Given
        val resume = nothing.copy(projects = listOf(Project(name = "Note G", description = null, highlights = emptyList(), period = Period(null, null), url = null)))

        // When
        val empty = resume.isEmpty

        // Then
        assertFalse(empty)
    }

    @Test
    fun `given only a skill group, when checking the resume, then there is something to show`() {
        // Given
        val resume = nothing.copy(skills = listOf(SkillGroup(name = "Maths", keywords = emptyList())))

        // When
        val empty = resume.isEmpty

        // Then
        assertFalse(empty)
    }

    @Test
    fun `given only a degree, when checking the resume, then there is something to show`() {
        // Given
        val resume = nothing.copy(education = listOf(Education(institution = "Example University", degree = null, period = null)))

        // When
        val empty = resume.isEmpty

        // Then
        assertFalse(empty)
    }
}
