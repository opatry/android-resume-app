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

import net.opatry.resume.model.Resume

/** Picking a tab replaces the whole stack with that section: tabs do not pile up. */
fun List<Route>.openTab(tab: Route): List<Route> = listOf(tab)

/** Opening a detail goes one level deeper, on top of its section; a detail already open is replaced. */
fun List<Route>.openDetail(detail: Route): List<Route> =
    takeWhile { it !is Route.Job && it !is Route.Project } + detail

/**
 * Goes back one level. From a section, back returns to the start tab first, and only from there does the stack
 * stay as it is, so the system leaves the app.
 */
fun List<Route>.back(start: Route): List<Route> = when {
    size > 1 -> dropLast(1)
    first() != start -> listOf(start)
    else -> this
}

/** The sections this resume has, in tab order. Only a section with content gets a tab. */
fun Resume.visibleSections(): List<Route> = listOfNotNull(
    Route.Profile.takeIf { profile != null },
    Route.Work.takeIf { jobs.isNotEmpty() },
    Route.Projects.takeIf { projects.isNotEmpty() },
    Route.Skills.takeIf { skills.isNotEmpty() },
)
