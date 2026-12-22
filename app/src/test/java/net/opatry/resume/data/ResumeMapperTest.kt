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

import net.opatry.json.resume.JsonResumeJson
import net.opatry.json.resume.model.JsonResume
import net.opatry.resume.model.MonthYear
import net.opatry.resume.model.ProfileLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeMapperTest {

    @Test
    fun `given a profile link without an address, when mapping the resume, then that link is left out`() {
        // Given
        val wire = decode("""{"basics":{"name":"Ada","profiles":[{"network":"GitHub","url":"https://gh.test/ada"},{"network":"X"}]}}""")

        // When
        val profile = wire.toResume().profile

        // Then
        assertEquals(listOf(ProfileLink("GitHub", "https://gh.test/ada")), profile?.links)
    }

    @Test
    fun `given a job without an end date, when mapping the resume, then the job is still running`() {
        // Given
        val wire = decode("""{"work":[{"company":"Analytical Engine Co","startDate":"2019-03-01"}]}""")

        // When
        val job = wire.toResume().jobs.single()

        // Then
        assertEquals(MonthYear(2019, 3), job.period.start)
        assertNull(job.period.end)
    }

    @Test
    fun `given a project with its dates, when mapping the resume, then both months are read back as written`() {
        // Given
        val wire = decode("""{"projects":[{"name":"Note G","startDate":"2015-06-01","endDate":"2016-02-28"}]}""")

        // When
        val project = wire.toResume().projects.single()

        // Then
        assertEquals(MonthYear(2015, 6), project.period.start)
        assertEquals(MonthYear(2016, 2), project.period.end)
    }

    @Test
    fun `given a document with no basics and no sections, when mapping the resume, then nothing is shown`() {
        // Given
        val wire = decode("""{"meta":{"theme":"elegant"}}""")

        // When
        val resume = wire.toResume()

        // Then
        assertNull(resume.profile)
        assertTrue(resume.isEmpty)
    }

    private fun decode(json: String): JsonResume = JsonResumeJson.decodeFromString(json)
}
