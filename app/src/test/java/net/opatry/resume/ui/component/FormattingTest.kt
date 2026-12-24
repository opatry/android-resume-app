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

package net.opatry.resume.ui.component

import net.opatry.resume.model.Language
import net.opatry.resume.model.Location
import net.opatry.resume.model.MonthYear
import net.opatry.resume.model.Period
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FormattingTest {

    @Test
    fun `given a date known to the year only, when formatting it, then only the year is shown`() {
        // Given
        val date = MonthYear(2025, null)

        // When
        val text = date.format(Locale.ENGLISH)

        // Then
        assertEquals("2025", text)
    }

    @Test
    fun `given a date known to the month, when formatting it, then the month and year are shown`() {
        // Given
        val date = MonthYear(2019, 3)

        // When
        val text = date.format(Locale.ENGLISH)

        // Then
        assertEquals("Mar 2019", text)
    }

    @Test
    fun `given a phone in French, when formatting a date, then the month is in French`() {
        // Given
        val date = MonthYear(2019, 3)

        // When
        val text = date.format(Locale.FRENCH)

        // Then
        assertEquals("mars 2019", text)
    }

    @Test
    fun `given a degree with its months, when keeping its years, then the months are gone`() {
        // Given
        val period = Period(MonthYear(2007, 9), MonthYear(2009, 6))

        // When
        val years = period.inYears()

        // Then
        assertEquals(Period(MonthYear(2007, null), MonthYear(2009, null)), years)
    }

    @Test
    fun `given a city abroad, when formatting it, then the country is in the language of the phone`() {
        // Given
        val location = Location(city = "Munich", countryCode = "DE")

        // When
        val texts = listOf(Locale.ENGLISH, Locale.FRENCH).map(location::format)

        // Then
        assertEquals(listOf("Munich, Germany", "Munich, Allemagne"), texts)
    }

    @Test
    fun `given a location known in part, when formatting it, then only the known part is shown`() {
        // Given
        val locations = listOf(Location("Nantes", null), Location(null, "FR"), Location("Nantes", "not a code"))

        // When
        val texts = locations.map { it.format(Locale.ENGLISH) }

        // Then
        assertEquals(listOf("Nantes", "France", "Nantes, not a code"), texts)
    }

    @Test
    fun `given languages, when formatting them, then a fluency reads as a word and a level keeps its capital`() {
        // Given
        val languages = listOf(Language("Français", null), Language("Anglais", "Courant"), Language("Allemand", "B2"))

        // When
        val texts = languages.map { it.format() }

        // Then
        assertEquals(listOf("Français", "Anglais (courant)", "Allemand (B2)"), texts)
    }
}
