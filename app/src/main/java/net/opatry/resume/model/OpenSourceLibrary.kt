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

/** A library or font the app is built with, as the credits list it. */
data class OpenSourceLibrary(
    val name: String,
    val version: String?,
    val provider: String?,
    val website: String?,
    val licenses: List<String>,
)

/** What one [provider] made. A null [provider] gathers the libraries that name no author. */
data class CreditGroup(
    val provider: String?,
    val libraries: List<OpenSourceLibrary>,
)

/**
 * The libraries under their author, both in alphabetical order, the ones without an author last. A project often ships
 * several artifacts under one name: it is listed once.
 */
fun List<OpenSourceLibrary>.groupedByProvider(): List<CreditGroup> = groupBy { it.provider }
    .map { (provider, libraries) ->
        CreditGroup(
            provider = provider,
            libraries = libraries.distinctBy { it.name }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }),
        )
    }
    .sortedWith(compareBy(nullsLast(String.CASE_INSENSITIVE_ORDER)) { it.provider })
