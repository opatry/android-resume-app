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

package net.opatry.resume.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CreditsParserTest {

    private val blob = """
        {
          "libraries": [
            {
              "uniqueId": "io.coil-kt.coil3:coil-compose",
              "artifactVersion": "3.3.0",
              "name": "Coil Compose",
              "description": "An image loading library for Android and Compose Multiplatform.",
              "website": "https://github.com/coil-kt/coil",
              "developers": [{ "name": "Coil Contributors" }],
              "licenses": ["Apache-2.0"]
            },
            {
              "uniqueId": "androidx.room:room-runtime",
              "artifactVersion": "2.8.4",
              "name": "Room-Runtime",
              "organization": { "name": "The Android Open Source Project" },
              "developers": [{ "name": "The Android Open Source Project" }],
              "licenses": ["Apache-2.0"]
            },
            {
              "uniqueId": "dev.example:nameless",
              "artifactVersion": "0.1",
              "licenses": []
            }
          ],
          "licenses": {
            "Apache-2.0": {
              "name": "Apache License 2.0",
              "url": "https://spdx.org/licenses/Apache-2.0.html",
              "hash": "Apache-2.0"
            }
          }
        }
    """.trimIndent()

    @Test
    fun `given a library row, when parsed, then it keeps its version, provider and licence name`() {
        // When
        val coil = CreditsParser().parse(blob).single { it.name == "Coil Compose" }

        // Then
        assertEquals("3.3.0", coil.version)
        assertEquals("Coil Contributors", coil.provider)
        assertEquals("https://github.com/coil-kt/coil", coil.website)
        assertEquals(listOf("Apache License 2.0"), coil.licenses)
    }

    @Test
    fun `given a library with an organization and developers, when parsed, then the organization is the provider`() {
        // When
        val room = CreditsParser().parse(blob).single { it.name == "Room-Runtime" }

        // Then
        assertEquals("The Android Open Source Project", room.provider)
    }

    @Test
    fun `given a library without a website, when parsed, then it links to maven search`() {
        // Given
        val withoutWebsite = blob.replace("\"website\": \"https://github.com/coil-kt/coil\",", "")

        // When
        val coil = CreditsParser().parse(withoutWebsite).single { it.name == "Coil Compose" }

        // Then
        assertEquals("https://search.maven.org/", coil.website)
    }

    @Test
    fun `given a nameless row, when parsed, then it is dropped and the other rows are kept`() {
        // When
        val names = CreditsParser().parse(blob).map { it.name }

        // Then
        assertTrue("Coil Compose" in names)
        assertFalse(names.any { it.isBlank() })
        assertTrue("Room-Runtime" in names)
    }

    @Test
    fun `given a blob, when parsed, then lucide is credited although no dependency declares it`() {
        // When
        val lucide = CreditsParser().parse(blob).single { it.name == "Lucide" }

        // Then
        assertEquals("Lucide", lucide.provider)
        assertEquals(listOf("ISC License"), lucide.licenses)
    }

    private fun blob(libraries: String) = """
        {
          "libraries": [$libraries],
          "licenses": {
            "Apache-2.0": { "name": "Apache License 2.0", "url": "https://spdx.org/licenses/Apache-2.0.html", "hash": "Apache-2.0" }
          }
        }
    """.trimIndent()

    private fun row(name: String, extra: String = "", id: String = "dev.example:$name") = """
        { "uniqueId": "$id", "artifactVersion": "1.0", "name": "$name", "licenses": ["Apache-2.0"]$extra }
    """.trimIndent()

    @Test
    fun `given a blank version, when parsed, then the library has no version`() {
        // Given
        val json = blob(row("Blank", extra = "").replace("\"artifactVersion\": \"1.0\"", "\"artifactVersion\": \" \""))

        // When
        val library = CreditsParser().parse(json).single { it.name == "Blank" }

        // Then
        assertEquals(null, library.version)
    }

    @Test
    fun `given no organization and no developers, when parsed, then the library has no provider`() {
        // When
        val library = CreditsParser().parse(blob(row("Alone", extra = ""))).single { it.name == "Alone" }

        // Then
        assertEquals(null, library.provider)
    }

    @Test
    fun `given four developers, when parsed, then the provider names the first three`() {
        // Given
        val developers = """, "developers": [{ "name": "Ada" }, { "name": "Grace" }, { "name": "Linus" }, { "name": "Ken" }]"""

        // When
        val library = CreditsParser().parse(blob(row("Crowd", extra = developers))).single { it.name == "Crowd" }

        // Then
        assertEquals("Ada, Grace, Linus", library.provider)
    }

    @Test
    fun `given a blank website, when parsed, then it links to maven search`() {
        // Given
        val json = blob(row("Blank site", extra = ", \"website\": \" \""))

        // When
        val library = CreditsParser().parse(json).single { it.name == "Blank site" }

        // Then
        assertEquals("https://search.maven.org/", library.website)
    }

    @Test
    fun `given a row with a blank name, when parsed, then it is dropped`() {
        // Given
        val json = blob(row(" ", id = "dev.example:blank") + ", " + row("Kept"))

        // When
        val names = CreditsParser().parse(json).map { it.name }

        // Then
        assertEquals(listOf("Kept", "Lucide", "Familjen Grotesk", "Atkinson Hyperlegible Next"), names)
    }

    @Test
    fun `given a row without a unique id, when parsed, then it is dropped`() {
        // Given
        val json = blob("""{ "name": "No id", "artifactVersion": "1.0", "licenses": [] }""" + ", " + row("Kept"))

        // When
        val names = CreditsParser().parse(json).map { it.name }

        // Then
        assertEquals(listOf("Kept", "Lucide", "Familjen Grotesk", "Atkinson Hyperlegible Next"), names)
    }

    @Test
    fun `given an entry that is not a library, when parsed, then it is dropped`() {
        // Given
        val json = blob(""""not a library", """ + row("Kept"))

        // When
        val names = CreditsParser().parse(json).map { it.name }

        // Then
        assertEquals(listOf("Kept", "Lucide", "Familjen Grotesk", "Atkinson Hyperlegible Next"), names)
    }

    @Test
    fun `given a blob without a libraries array, when parsed, then it fails instead of listing nothing`() {
        // Given
        val json = """{ "licenses": {} }"""

        // When
        val failure = assertThrows(IllegalStateException::class.java) { CreditsParser().parse(json) }

        // Then
        assertEquals("the credits blob has no libraries array", failure.message)
    }

    @Test
    fun `given a blob listing no library, when parsed, then it fails instead of listing nothing`() {
        // Given
        val json = blob("")

        // When
        val failure = assertThrows(IllegalStateException::class.java) { CreditsParser().parse(json) }

        // Then
        assertEquals("the credits blob lists no library", failure.message)
    }

    @Test
    fun `given no version, when parsed, then the library has no version`() {
        // Given
        val json = blob("""{ "uniqueId": "dev.example:bare", "name": "Bare", "licenses": ["Apache-2.0"] }""")

        // When
        val library = CreditsParser().parse(json).single { it.name == "Bare" }

        // Then
        assertEquals(null, library.version)
    }

    @Test
    fun `given a blank organization, when parsed, then the first developer is the provider`() {
        // Given
        val json = blob(row("Blank org", extra = ", \"organization\": { \"name\": \" \" }, \"developers\": [{ \"name\": \"Ada\" }]"))

        // When
        val library = CreditsParser().parse(json).single { it.name == "Blank org" }

        // Then
        assertEquals("Ada", library.provider)
    }

    @Test
    fun `given a row whose name is an object, when parsed, then it is dropped`() {
        // Given
        val json = blob("""{ "uniqueId": "dev.example:object", "name": { "text": "x" }, "licenses": [] }, """ + row("Kept"))

        // When
        val names = CreditsParser().parse(json).map { it.name }

        // Then
        assertEquals(listOf("Kept", "Lucide", "Familjen Grotesk", "Atkinson Hyperlegible Next"), names)
    }

    @Test
    fun `given a blob, when parsed, then the bundled fonts are credited under the open font license`() {
        // When
        val fonts = CreditsParser().parse(blob).filter { it.licenses == listOf("SIL Open Font License 1.1") }

        // Then
        assertEquals(listOf("Familjen Grotesk", "Atkinson Hyperlegible Next"), fonts.map { it.name })
    }

    @Test
    fun `given google libraries that name nobody, when parsed, then they are credited to google and firebase`() {
        // Given
        val json = blob(
            row("tasks", id = "com.google.android.gms:play-services-tasks") + ", " +
                row("crashlytics", id = "com.google.firebase:firebase-crashlytics"),
        )

        // When
        val providers = CreditsParser().parse(json).associate { it.name to it.provider }

        // Then
        assertEquals("Google", providers["tasks"])
        assertEquals("Firebase", providers["crashlytics"])
    }

    @Test
    fun `given one author spelled in several ways, when parsed, then a single spelling is kept`() {
        // Given
        val json = blob(
            row("errorprone", extra = """, "organization": { "name": "Google LLC" }""") + ", " +
                row("ktor", extra = """, "organization": { "name": "Jetbrains Team" }"""),
        )

        // When
        val providers = CreditsParser().parse(json).associate { it.name to it.provider }

        // Then
        assertEquals("Google", providers["errorprone"])
        assertEquals("JetBrains Team", providers["ktor"])
    }

    @Test
    fun `given a library called by its whole id, when parsed, then only the artifact is kept`() {
        // Given
        val json = blob(row("com.google.firebase:firebase-common", id = "com.google.firebase:firebase-common"))

        // When
        val names = CreditsParser().parse(json).map { it.name }

        // Then
        assertEquals("firebase-common", names.first())
    }
}
