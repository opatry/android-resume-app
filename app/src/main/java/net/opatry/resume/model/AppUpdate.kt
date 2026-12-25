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

/** How the app offers an update: a flexible one downloads behind the app, an immediate one blocks it until installed. */
enum class AppUpdateKind { Flexible, Immediate }

/**
 * Maps the priority the publisher set on the release (Play's 0 to 5 scale) to an offer. The levels the workflow sets are
 * 1 (feature) and 3 (bugfix), offered flexibly, and 5 (hotfix), offered immediately. 0 means no offer.
 */
fun appUpdateKindFor(priority: Int): AppUpdateKind? = when {
    priority >= 5 -> AppUpdateKind.Immediate
    priority >= 1 -> AppUpdateKind.Flexible
    else -> null
}

/** What Play reports about the update for this install, reduced to what the app decides on. */
data class AppUpdateReport(val isAvailable: Boolean, val isDownloaded: Boolean, val priority: Int)
