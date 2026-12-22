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

import org.junit.Assert.assertEquals
import org.junit.Test

class RouteStackTest {

    @Test
    fun `given the work tab is open, when the projects tab is picked, then only projects is open`() {
        // Given
        val stack = listOf(Route.Work, Route.Job(1))

        // When
        val next = stack.openTab(Route.Projects)

        // Then
        assertEquals(listOf(Route.Projects), next)
    }

    @Test
    fun `given a job is open, when another job is opened, then the first job makes way for the second`() {
        // Given
        val stack = listOf(Route.Work, Route.Job(1))

        // When
        val next = stack.openDetail(Route.Job(2))

        // Then
        assertEquals(listOf(Route.Work, Route.Job(2)), next)
    }

    @Test
    fun `given a project is open, when a job is opened, then the project makes way for the job`() {
        // Given
        val stack = listOf(Route.Projects, Route.Project(0))

        // When
        val next = stack.openDetail(Route.Job(2))

        // Then
        assertEquals(listOf(Route.Projects, Route.Job(2)), next)
    }

    @Test
    fun `given a job is open, when going back, then the work tab stays open`() {
        // Given
        val stack = listOf(Route.Work, Route.Job(1))

        // When
        val next = stack.back(start = Route.Profile)

        // Then
        assertEquals(listOf(Route.Work), next)
    }

    @Test
    fun `given the skills tab is open, when going back, then the start tab opens first`() {
        // Given
        val stack = listOf<Route>(Route.Skills)

        // When
        val next = stack.back(start = Route.Profile)

        // Then
        assertEquals(listOf<Route>(Route.Profile), next)
    }

    @Test
    fun `given the start tab is open, when going back, then the stack stays as it is`() {
        // Given
        val stack = listOf<Route>(Route.Profile)

        // When
        val next = stack.back(start = Route.Profile)

        // Then
        assertEquals(listOf<Route>(Route.Profile), next)
    }
}
