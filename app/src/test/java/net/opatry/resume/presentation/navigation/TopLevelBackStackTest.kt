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

import androidx.compose.runtime.saveable.SaverScope
import net.opatry.resume.model.Job
import net.opatry.resume.model.Period
import net.opatry.resume.model.Profile
import net.opatry.resume.model.Project
import net.opatry.resume.model.Resume
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TopLevelBackStackTest {

    private val backStack = TopLevelBackStack(start = Route.Profile)

    @Test
    fun `given the start tab, when another tab is picked, then the start tab stays below it`() {
        // When
        backStack.select(Route.Skills)

        // Then
        assertEquals(listOf(Route.Profile, Route.Skills), backStack.entries)
        assertEquals(Route.Skills, backStack.section)
    }

    @Test
    fun `given a job is open, when the projects tab is picked, then work and its job are gone`() {
        // Given
        backStack.select(Route.Work)
        backStack.open(Route.Job(1))

        // When
        val reselected = backStack.select(Route.Projects)

        // Then
        assertFalse(reselected)
        assertEquals(listOf(Route.Profile, Route.Projects), backStack.entries)
    }

    @Test
    fun `given a job is open, when the work tab is picked, then the list of jobs comes back`() {
        // Given
        backStack.select(Route.Work)
        backStack.open(Route.Job(1))

        // When
        val reselected = backStack.select(Route.Work)

        // Then
        assertFalse(reselected)
        assertEquals(listOf(Route.Profile, Route.Work), backStack.entries)
    }

    @Test
    fun `given the skills tab, when the start tab is picked, then only the start tab is left`() {
        // Given
        backStack.select(Route.Skills)

        // When
        backStack.select(Route.Profile)

        // Then
        assertEquals(listOf<Route>(Route.Profile), backStack.entries)
    }

    @Test
    fun `given the skills tab, when it is picked again, then it is reported as already on screen`() {
        // Given
        backStack.select(Route.Skills)

        // When
        val reselected = backStack.select(Route.Skills)

        // Then
        assertTrue(reselected)
        assertEquals(listOf(Route.Profile, Route.Skills), backStack.entries)
    }

    @Test
    fun `given a job is open, when another job is opened, then the first job makes way for the second`() {
        // Given
        backStack.select(Route.Work)
        backStack.open(Route.Job(1))

        // When
        backStack.open(Route.Job(2))

        // Then
        assertEquals(listOf(Route.Profile, Route.Work, Route.Job(2)), backStack.entries)
        assertFalse(backStack.isAtSectionRoot)
    }

    @Test
    fun `given a job is open, when going back step by step, then work, the start tab and nothing more are left`() {
        // Given
        backStack.select(Route.Work)
        backStack.open(Route.Job(1))

        // When
        val visited = List(3) {
            backStack.goBack()
            backStack.entries.last()
        }

        // Then
        assertEquals(listOf(Route.Work, Route.Profile, Route.Profile), visited)
        assertTrue(backStack.isAtSectionRoot)
    }

    @Test
    fun `given a project is open, when the app is restored after process death, then the same project is open`() {
        // Given
        backStack.select(Route.Projects)
        backStack.open(Route.Project(4))

        // When
        val restored = restoreWith(resume(jobs = 2, projects = 5))

        // Then
        assertEquals(listOf(Route.Profile, Route.Projects, Route.Project(4)), restored)
    }

    @Test
    fun `given a project was open, when the app is restored with a resume without projects, then the start tab is shown`() {
        // Given
        backStack.select(Route.Projects)
        backStack.open(Route.Project(0))

        // When
        val restored = restoreWith(resume(jobs = 2, projects = 0))

        // Then
        assertEquals(listOf(Route.Profile), restored)
    }

    @Test
    fun `given the last project was open, when the app is restored with fewer projects, then the list of projects is shown`() {
        // Given
        backStack.select(Route.Projects)
        backStack.open(Route.Project(4))

        // When
        val restored = restoreWith(resume(jobs = 2, projects = 4))

        // Then
        assertEquals(listOf(Route.Profile, Route.Projects), restored)
    }

    @Test
    fun `given the last job was open, when the app is restored with fewer jobs, then the list of jobs is shown`() {
        // Given
        backStack.select(Route.Work)
        backStack.open(Route.Job(2))

        // When
        val restored = restoreWith(resume(jobs = 2, projects = 5))

        // Then
        assertEquals(listOf(Route.Profile, Route.Work), restored)
    }

    @Test
    fun `given a job was open, when the app is restored with a resume without a profile, then work is the start tab`() {
        // Given
        backStack.select(Route.Work)
        backStack.open(Route.Job(1))

        // When
        val restored = restoreWith(resume(jobs = 2, projects = 5).copy(profile = null))

        // Then
        assertEquals(listOf(Route.Work, Route.Job(1)), restored)
    }

    @Test
    fun `given the about sheet is open, when credits are opened above it, then both stay in the stack`() {
        // Given
        backStack.open(Route.About)

        // When
        backStack.open(Route.Credits)

        // Then
        assertEquals(listOf(Route.Profile, Route.About, Route.Credits), backStack.entries)
        assertFalse(backStack.isAtSectionRoot)
    }

    @Test
    fun `given credits above the about sheet, when going back, then the about sheet comes back before the profile`() {
        // Given
        backStack.open(Route.About)
        backStack.open(Route.Credits)

        // When
        backStack.goBack()

        // Then
        assertEquals(listOf(Route.Profile, Route.About), backStack.entries)
    }

    @Test
    fun `given the about sheet and credits are open, when the work tab is picked, then they are both gone`() {
        // Given
        backStack.open(Route.About)
        backStack.open(Route.Credits)

        // When
        backStack.select(Route.Work)

        // Then
        assertEquals(listOf(Route.Profile, Route.Work), backStack.entries)
    }

    @Test
    fun `given the about sheet and credits are open, when the app is restored, then both are open again`() {
        // Given
        backStack.open(Route.About)
        backStack.open(Route.Credits)

        // When
        val restored = restoreWith(resume(jobs = 2, projects = 5))

        // Then
        assertEquals(listOf(Route.Profile, Route.About, Route.Credits), restored)
    }

    @Test
    fun `given the developer tools are open above the about sheet, when the app is restored, then both are open again`() {
        // Given
        backStack.open(Route.About)
        backStack.open(Route.Developer)

        // When
        val restored = restoreWith(resume(jobs = 2, projects = 5))

        // Then
        assertEquals(listOf(Route.Profile, Route.About, Route.Developer), restored)
    }

    @Test
    fun `given the about sheet is open, when the app is restored without a profile, then work is the start tab`() {
        // Given
        backStack.open(Route.About)

        // When
        val restored = restoreWith(resume(jobs = 2, projects = 5).copy(profile = null))

        // Then
        assertEquals(listOf(Route.Work), restored)
    }

    private fun restoreWith(resume: Resume): List<Route>? {
        val saver = TopLevelBackStack.saver(resume)
        val saved = with(saver) { SaverScope { true }.save(backStack) }
        return saver.restore(requireNotNull(saved))?.entries
    }

    private fun resume(jobs: Int, projects: Int) = Resume(
        profile = Profile(name = "Ada", label = null, summary = null, pictureUrl = null, websiteUrl = null, links = emptyList()),
        jobs = List(jobs) {
            Job(company = null, position = null, Period(null, null), summary = null, highlights = emptyList(), websiteUrl = null)
        },
        projects = List(projects) {
            Project(name = null, description = null, highlights = emptyList(), Period(null, null), url = null)
        },
        skills = emptyList(),
    )
}
