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

/** None: nothing to offer. Flexible: downloads behind the app. Immediate: blocks the app until installed. */
enum class AppUpdateKind { None, Flexible, Immediate }

/** InProgress: accepted by the user, and not finished. Downloaded: a flexible update waiting for a restart. */
enum class AppUpdateStatus { None, Available, InProgress, Downloaded }

private const val FEATURE_PRIORITY = 1
private const val BUGFIX_PRIORITY = 3
private const val HOTFIX_PRIORITY = 5

private val FLEXIBLE_PRIORITIES = setOf(FEATURE_PRIORITY, BUGFIX_PRIORITY)

/** The kind to offer for [priority], among the ones Play allows. A hotfix that cannot block the app is still offered. */
fun appUpdateKindFor(priority: Int, allowedKinds: Set<AppUpdateKind>): AppUpdateKind {
    val preferredKinds = when (priority) {
        HOTFIX_PRIORITY -> listOf(AppUpdateKind.Immediate, AppUpdateKind.Flexible)
        in FLEXIBLE_PRIORITIES -> listOf(AppUpdateKind.Flexible)
        else -> emptyList()
    }
    return preferredKinds.firstOrNull { it in allowedKinds } ?: AppUpdateKind.None
}

/**
 * What Play reports about the update for this install, reduced to what the app decides on. [priority] and
 * [allowedKinds] say how to offer an update: they only mean something when it is [AppUpdateStatus.Available].
 */
data class AppUpdateReport(
    val status: AppUpdateStatus,
    val priority: Int,
    val versionCode: Int,
    val allowedKinds: Set<AppUpdateKind>,
)
