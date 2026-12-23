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

import com.mikepenz.aboutlibraries.Libs
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import net.opatry.resume.model.OpenSourceLibrary

/**
 * Reads the `aboutlibraries.json` blob the AboutLibraries Gradle plugin generates, then adds the assets no
 * dependency POM carries: the icons and the fonts.
 */
class CreditsParser {

    fun parse(json: String): List<OpenSourceLibrary> {
        val libs = Libs.Builder()
            .withJson(dropIncompleteLibraries(json))
            .build()
        // The core logs a blob it cannot read and answers with no library: that is a failure, not an empty credits list.
        check(libs.libraries.isNotEmpty()) { "the credits blob lists no library" }
        val generated = libs.libraries.map { library ->
            OpenSourceLibrary(
                name = library.name,
                version = library.artifactVersion?.takeIf { it.isNotBlank() },
                provider = library.organization?.name?.takeIf { it.isNotBlank() }
                    ?: library.developers
                        .mapNotNull { it.name }
                        .filter { it.isNotBlank() }
                        .take(MAX_DEVELOPERS)
                        .takeIf { it.isNotEmpty() }
                        ?.joinToString(", "),
                website = library.website?.takeIf { it.isNotBlank() } ?: DEFAULT_WEBSITE,
                licenses = library.licenses.map { license -> license.name },
            )
        }
        return generated + handCredited
    }

    // The core parser aborts the whole blob when one row lacks a name or an id, so incomplete rows are dropped first.
    private fun dropIncompleteLibraries(json: String): String {
        val root = Json.parseToJsonElement(json).jsonObject
        val libraries = root["libraries"]?.jsonArray ?: error("the credits blob has no libraries array")
        val complete = libraries.filter { element ->
            val library = element as? JsonObject ?: return@filter false
            library.string("name") != null && library.string("uniqueId") != null
        }
        return Json.encodeToString(
            JsonObject.serializer(),
            JsonObject(root + ("libraries" to JsonArray(complete))),
        )
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }

    private val handCredited = listOf(
        OpenSourceLibrary(
            name = "Lucide",
            version = null,
            provider = "Lucide",
            website = LUCIDE_URL,
            licenses = listOf("ISC License"),
        ),
    )

    private companion object {
        const val DEFAULT_WEBSITE = "https://search.maven.org/"
        const val LUCIDE_URL = "https://lucide.dev"
        const val MAX_DEVELOPERS = 3
    }
}
