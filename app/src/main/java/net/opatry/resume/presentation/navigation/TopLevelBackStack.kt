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

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import kotlinx.serialization.json.Json
import net.opatry.resume.model.Resume

/**
 * The start section, then the current section when it is another one, then at most one detail.
 * The start section stays below the others, so going back from any tab returns to it before leaving the app.
 */
class TopLevelBackStack private constructor(initial: List<Route>) {
    constructor(start: Route.Section) : this(listOf(start))

    private val stack = mutableStateListOf<Route>().apply { addAll(initial) }

    val entries: List<Route> get() = stack

    val section: Route.Section get() = stack.filterIsInstance<Route.Section>().last()

    val isAtSectionRoot: Boolean get() = stack.last() is Route.Section

    /** Returns true when [section] was already on screen, which asks for a scroll to its top. */
    fun select(section: Route.Section): Boolean {
        if (stack.last() == section) return true
        // The start section is never removed: NavDisplay does not accept an empty stack.
        stack.removeRange(1, stack.size)
        if (stack.first() != section) stack.add(section)
        return false
    }

    /** Opens [detail] above the current section, in place of a detail already open. */
    fun open(detail: Route.Detail) {
        stack.removeAll { it is Route.Detail }
        stack.add(detail)
    }

    /**
     * Turns the detail on screen into its sibling [step] places away, among [count] details of its kind, in place of
     * the one shown: back then returns to the list, not to the detail left. Returns false when there is no such sibling.
     */
    fun page(step: Int, count: Int): Boolean {
        val detail = stack.last() as? Route.Detail ?: return false
        val next = detail.index + step
        if (next !in 0 until count) return false
        stack[stack.lastIndex] = when (detail) {
            is Route.Job -> Route.Job(next)
            is Route.Project -> Route.Project(next)
        }
        return true
    }

    fun goBack() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    companion object {
        /** The [resume] may have changed since the stack was saved, so only what it still has is restored. */
        fun saver(resume: Resume): Saver<TopLevelBackStack, String> = Saver(
            save = { Json.encodeToString<List<Route>>(it.entries.toList()) },
            restore = { TopLevelBackStack(Json.decodeFromString<List<Route>>(it).availableIn(resume)) },
        )
    }
}

private fun List<Route>.availableIn(resume: Resume): List<Route> {
    val sections = resume.visibleSections()
    val start = sections.first()
    val section = filterIsInstance<Route.Section>().last()
    if (section !in sections) return listOf(start)

    return listOf(start, section).distinct() + filterIsInstance<Route.Detail>().filter { detail ->
        when (detail) {
            is Route.Job -> detail.index in resume.jobs.indices
            is Route.Project -> detail.index in resume.projects.indices
        }
    }
}

/** The sections this resume has, in tab order. Only a section with content gets a tab. */
fun Resume.visibleSections(): List<Route.Section> = listOfNotNull(
    Route.Profile.takeIf { profile != null },
    Route.Work.takeIf { jobs.isNotEmpty() },
    Route.Projects.takeIf { projects.isNotEmpty() },
    Route.Skills.takeIf { skills.isNotEmpty() },
)
