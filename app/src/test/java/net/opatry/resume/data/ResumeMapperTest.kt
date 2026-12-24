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
import net.opatry.resume.model.Education
import net.opatry.resume.model.Language
import net.opatry.resume.model.Location
import net.opatry.resume.model.MonthYear
import net.opatry.resume.model.Period
import net.opatry.resume.model.ProfileLink
import net.opatry.resume.model.Resume
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeMapperTest {

    private val ownProjectUrl = OwnProjectUrl("https://github.com/opatry/android-resume-app")

    @Test
    fun `given a profile link without an address, when mapping the resume, then that link is left out`() {
        // Given
        val wire = decode("""{"basics":{"name":"Ada","profiles":[{"network":"GitHub","url":"https://gh.test/ada"},{"network":"X"}]}}""")

        // When
        val profile = map(wire).profile

        // Then
        assertEquals(listOf(ProfileLink("GitHub", "https://gh.test/ada")), profile?.links)
    }

    @Test
    fun `given French text with plain spaces, when mapping the resume, then no line can start with its punctuation`() {
        // Given
        val wire = decode(
            """
            {
              "basics": { "summary": "Mon rôle : coder" },
              "work": [{ "summary": "Prêt ? Oui !", "highlights": ["Un ; deux"] }],
              "projects": [{ "description": "Un style « papier » ici", "highlights": ["Banque : comptes"] }]
            }
            """,
        )

        // When
        val resume = map(wire)

        // Then
        assertEquals("Mon rôle\u00A0: coder", resume.profile?.summary)
        assertEquals("Prêt\u00A0? Oui\u00A0!", resume.jobs.single().summary)
        assertEquals(listOf("Un\u00A0; deux"), resume.jobs.single().highlights)
        assertEquals("Un style «\u00A0papier\u00A0» ici", resume.projects.single().description)
        assertEquals(listOf("Banque\u00A0: comptes"), resume.projects.single().highlights)
    }

    @Test
    fun `given text without a space before its punctuation, when mapping the resume, then it is left as written`() {
        // Given
        val wire = decode("""{"basics":{"summary":"My role: code, see https://ae.test. Ready? Yes!"}}""")

        // When
        val summary = map(wire).profile?.summary

        // Then
        assertEquals("My role: code, see https://ae.test. Ready? Yes!", summary)
    }

    @Test
    fun `given a job without an end date, when mapping the resume, then the job is still running`() {
        // Given
        val wire = decode("""{"work":[{"company":"Analytical Engine Co","startDate":"2019-03-01"}]}""")

        // When
        val job = map(wire).jobs.single()

        // Then
        assertEquals(MonthYear(2019, 3), job.period?.start)
        assertNull(job.period?.end)
    }

    @Test
    fun `given a project with its dates, when mapping the resume, then both months are read back as written`() {
        // Given
        val wire = decode("""{"projects":[{"name":"Note G","startDate":"2015-06-01","endDate":"2016-02-28"}]}""")

        // When
        val project = map(wire).projects.single()

        // Then
        assertEquals(MonthYear(2015, 6), project.period?.start)
        assertEquals(MonthYear(2016, 2), project.period?.end)
    }

    @Test
    fun `given a document with no basics and no sections, when mapping the resume, then nothing is shown`() {
        // Given
        val wire = decode("""{"meta":{"theme":"elegant"}}""")

        // When
        val resume = map(wire)

        // Then
        assertNull(resume.profile)
        assertTrue(resume.isEmpty)
    }

    @Test
    fun `given a resume listing this app as a project, when mapping the resume, then only the other projects are kept`() {
        // Given
        val wire = decode(
            """{"projects":[{"name":"This app","url":"https://github.com/opatry/android-resume-app/"},""" +
                """{"name":"Note G","url":"https://github.com/opatry/note-g"}]}""",
        )

        // When
        val projects = map(wire).projects

        // Then
        assertEquals(listOf("Note G"), projects.map { it.name })
    }

    @Test
    fun `given dates of a year or a month only, when mapping the resume, then nothing is made up`() {
        // Given
        val wire = decode("""{"work":[{"company":"Analytical Engine Co","startDate":"2025","endDate":"2026-04"}]}""")

        // When
        val period = map(wire).jobs.single().period

        // Then
        assertEquals(MonthYear(2025, null), period?.start)
        assertEquals(MonthYear(2026, 4), period?.end)
    }

    @Test
    fun `given a job with an end date only, when mapping the resume, then that date is kept`() {
        // Given
        val wire = decode("""{"work":[{"company":"Analytical Engine Co","endDate":"2016-02-28"}]}""")

        // When
        val period = map(wire).jobs.single().period

        // Then
        assertEquals(Period(start = null, end = MonthYear(2016, 2)), period)
    }

    @Test
    fun `given a job whose end date cannot be read, when mapping the resume, then it loses its dates instead of looking current`() {
        // Given
        val wire = decode(
            """{"work":[{"company":"Analytical Engine Co","startDate":"2019-03-01","endDate":"soon"},""" +
                """{"company":"Difference Ltd","startDate":"2010-01-15","endDate":"2012-11-30"}]}""",
        )
        val causes = mutableListOf<String?>()

        // When
        val jobs = wire.toResume(ownProjectUrl, onUnreadableDate = { causes += it.message }).jobs

        // Then
        assertEquals(listOf("Analytical Engine Co", "Difference Ltd"), jobs.map { it.company })
        assertEquals(listOf(null, Period(MonthYear(2010, 1), MonthYear(2012, 11))), jobs.map { it.period })
        assertEquals(1, causes.size)
    }

    @Test
    fun `fixture lock - given the anonymised snapshot of the live resume, when mapping it, then every date is read`() {
        // Given
        val wire = decode(
            checkNotNull(javaClass.getResourceAsStream("/resume.fixture.json")).bufferedReader().use { it.readText() },
        )

        // When
        val resume = map(wire)

        // Then
        assertEquals("Jane Doe", resume.profile?.name)
        assertEquals(
            listOf(
                Period(MonthYear(2018, 4), MonthYear(2024, 9)),
                Period(MonthYear(2016, 7), MonthYear(2018, 3)),
                Period(MonthYear(2013, 9), MonthYear(2016, 6)),
                Period(MonthYear(2009, 4), MonthYear(2013, 8)),
            ),
            resume.jobs.map { it.period },
        )
        assertEquals(
            listOf(
                Period(MonthYear(2015, 1), MonthYear(2024, 9)),
                Period(MonthYear(2017, 8), MonthYear(2019, 1)),
                Period(MonthYear(2021, 8), MonthYear(2022, 1)),
                Period(MonthYear(2012, 1), MonthYear(2013, 1)),
                Period(MonthYear(2024, 9), MonthYear(2024, 10)),
            ),
            resume.projects.map { it.period },
        )
        assertEquals(
            listOf(
                Period(MonthYear(2007, 9), MonthYear(2009, 6)),
                Period(MonthYear(2003, 9), MonthYear(2007, 6)),
            ),
            resume.education.map { it.period },
        )
        assertEquals(listOf("Readings", "Running"), resume.profile?.interests)
    }

    private fun decode(json: String): JsonResume = JsonResumeJson.decodeFromString(json)

    /** Every date is expected to be readable. */
    private fun map(wire: JsonResume): Resume = wire.toResume(ownProjectUrl, onUnreadableDate = { throw it })

    @Test
    fun `given a document with optional fields left out, when mapping the resume, then the missing values stay empty and nothing fails`() {
        // Given
        val wire = decode(
            """{"basics":{"name":"Ada"},"work":[{"company":"Analytical Engine Co"}],""" +
                """"projects":[{"name":"Note G"}],"skills":[{"name":"Maths"}]}""",
        )

        // When
        val resume = map(wire)

        // Then
        assertEquals("Ada", resume.profile?.name)
        assertEquals(emptyList<ProfileLink>(), resume.profile?.links)
        val job = resume.jobs.single()
        assertEquals(emptyList<String>(), job.highlights)
        assertNull(job.period)
        val project = resume.projects.single()
        assertEquals(emptyList<String>(), project.highlights)
        assertNull(project.period)
        assertEquals(emptyList<String>(), resume.skills.single().keywords)
    }

    @Test
    fun `given a profile link with an address but no network name, when mapping the resume, then that link is left out`() {
        // Given
        val wire = decode("""{"basics":{"profiles":[{"url":"https://gh.test/ada"},{"network":"GitHub","url":"https://gh.test/ada"}]}}""")

        // When
        val links = map(wire).profile?.links

        // Then
        assertEquals(listOf(ProfileLink("GitHub", "https://gh.test/ada")), links)
    }

    @Test
    fun `given a job and a project with their details, when mapping the resume, then the details reach the screen`() {
        // Given
        val wire = decode(
            """{"work":[{"company":"Analytical Engine Co","position":"Engineer","website":"https://ae.test",""" +
                """"highlights":["Wrote the first program"]}],""" +
                """"projects":[{"name":"Note G","description":"Notes","url":"https://note.test",""" +
                """"highlights":["Shipped offline"]}]}""",
        )

        // When
        val resume = map(wire)

        // Then
        val job = resume.jobs.single()
        assertEquals("Engineer", job.position)
        assertEquals("https://ae.test", job.websiteUrl)
        assertEquals(listOf("Wrote the first program"), job.highlights)
        val project = resume.projects.single()
        assertEquals("Notes", project.description)
        assertEquals("https://note.test", project.url)
        assertEquals(listOf("Shipped offline"), project.highlights)
    }

    @Test
    fun `given a city and a country, when mapping the resume, then the profile has its location`() {
        // Given
        val wire = decode("""{"basics":{"location":{"city":"Nantes","countryCode":"FR","postalCode":"44100"}}}""")

        // When
        val location = map(wire).profile?.location

        // Then
        assertEquals(Location(city = "Nantes", countryCode = "FR"), location)
    }

    @Test
    fun `given a location known in part, when mapping the resume, then only the known part is kept`() {
        // Given
        val cityOnly = decode("""{"basics":{"location":{"city":"Nantes","countryCode":""}}}""")
        val countryOnly = decode("""{"basics":{"location":{"countryCode":"FR"}}}""")

        // When
        val locations = listOf(cityOnly, countryOnly).map { map(it).profile?.location }

        // Then
        assertEquals(listOf(Location("Nantes", null), Location(null, "FR")), locations)
    }

    @Test
    fun `given a location with neither city nor country, when mapping the resume, then there is no location`() {
        // Given
        val wire = decode("""{"basics":{"location":{"city":"","region":"Somewhere"}}}""")

        // When
        val profile = map(wire).profile

        // Then
        assertNull(profile?.location)
    }

    @Test
    fun `given languages with and without a fluency, when mapping the resume, then only the unnamed one is left out`() {
        // Given
        val wire = decode(
            """{"basics":{},"languages":[{"language":"French"},{"language":"English","fluency":"Fluent"},""" +
                """{"language":"Spanish","fluency":""},{"fluency":"Fluent"}]}""",
        )

        // When
        val languages = map(wire).profile?.languages

        // Then
        assertEquals(listOf(Language("French", null), Language("English", "Fluent"), Language("Spanish", null)), languages)
    }

    @Test
    fun `given an interest without keywords, when mapping the resume, then its name stands for it`() {
        // Given
        val wire = decode(
            """{"basics":{},"interests":[{"name":"Reading"},{"name":"Sport","keywords":["Football","Running"]},{}]}""",
        )

        // When
        val interests = map(wire).profile?.interests

        // Then
        assertEquals(listOf("Reading", "Football", "Running"), interests)
    }

    @Test
    fun `given degrees more or less detailed, when mapping the resume, then each one shows what is known`() {
        // Given
        val wire = decode(
            """{"education":[{"institution":"Example University","studyType":"Master","area":"Maths",""" +
                """"startDate":"2007-09-01","endDate":"2009-06-30"},{"institution":"","area":"Physics"},{"studyType":""}]}""",
        )

        // When
        val education = map(wire).education

        // Then
        assertEquals(
            listOf(
                Education("Example University", "Master Maths", Period(MonthYear(2007, 9), MonthYear(2009, 6))),
                Education(institution = null, degree = "Physics", period = null),
                Education(institution = null, degree = null, period = null),
            ),
            education,
        )
    }
}
