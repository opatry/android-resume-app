/*
 Copyright 2026 Olivier Patry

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

import org.junit.Assert.assertEquals
import org.junit.Test

class OpenSourceLibraryTest {

    private fun library(name: String, provider: String?, version: String = "1.0") =
        OpenSourceLibrary(name, version, provider, website = null, licenses = emptyList())

    @Test
    fun `given libraries of several authors, when grouped, then authors and their libraries are in alphabetical order`() {
        // Given
        val libraries = listOf(
            library("okio", provider = "Square"),
            library("navigation", provider = "Android"),
            library("Activity", provider = "Android"),
            library("coil", provider = "coil contributors"),
        )

        // When
        val groups = libraries.groupedByProvider()

        // Then
        assertEquals(
            listOf(
                "Android" to listOf("Activity", "navigation"),
                "coil contributors" to listOf("coil"),
                "Square" to listOf("okio"),
            ),
            groups.map { group -> group.provider to group.libraries.map { it.name } },
        )
    }

    @Test
    fun `given a library without an author, when grouped, then it comes last`() {
        // Given
        val libraries = listOf(library("orphan", provider = null), library("okio", provider = "Square"))

        // When
        val groups = libraries.groupedByProvider()

        // Then
        assertEquals(listOf("Square", null), groups.map { it.provider })
    }

    @Test
    fun `given artifacts sharing a name and an author, when grouped, then the project is listed once`() {
        // Given
        val libraries = listOf(library("Koin", provider = "Koin team"), library("Koin", provider = "Koin team"))

        // When
        val groups = libraries.groupedByProvider()

        // Then
        assertEquals(listOf("Koin"), groups.single().libraries.map { it.name })
    }
}
