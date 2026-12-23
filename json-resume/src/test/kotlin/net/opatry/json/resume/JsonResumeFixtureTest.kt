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

package net.opatry.json.resume

import org.junit.Assert.assertEquals
import org.junit.Test

class JsonResumeFixtureTest {

    @Test
    fun `fixture lock - given the anonymised snapshot of the live resume, when decoding it, then its sections keep their counts`() {
        // Given
        val json = checkNotNull(javaClass.getResourceAsStream("/resume.fixture.json")) {
            "resume.fixture.json is missing from the test resources"
        }.bufferedReader().use { it.readText() }

        // When
        val resume = JsonResumeJson.decodeFromString<net.opatry.json.resume.model.JsonResume>(json)

        // Then
        assertEquals("Jane Doe", resume.basics?.name)
        assertEquals(4, resume.work?.size)
        assertEquals(5, resume.projects?.size)
        assertEquals(4, resume.skills?.size)
    }
}
