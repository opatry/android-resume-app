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

package net.opatry.resume.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Keys of the resume back stack, either a [Section] (a bottom bar tab) or a [Detail] opened from one.
 * Keys hold only primitives, so the stack survives process death.
 */
@Serializable
sealed interface Route : NavKey {
    /** The root of a bottom bar tab. */
    @Serializable
    sealed interface Section : Route

    /** A screen opened from a section, above it. Details stack: each one opens above the previous. */
    @Serializable
    sealed interface Detail : Route

    @Serializable
    data object Profile : Section

    @Serializable
    data object Work : Section

    @Serializable
    data object Projects : Section

    @Serializable
    data object Skills : Section

    /** A job of the [Work] section, by its position in the resume. */
    @Serializable
    data class Job(val index: Int) : Detail

    /** A project of the [Projects] section, by its position in the resume. */
    @Serializable
    data class Project(val index: Int) : Detail

    /** The app itself: what it is, where its code lives, how to reach me. Opened from the profile. */
    @Serializable
    data object About : Detail

    /** The open source libraries and fonts the app is built with, opened from [About]. */
    @Serializable
    data object Credits : Detail

    /** Tools for developers, opened from [About]. Its screen exists in debug builds only. */
    @Serializable
    data object Developer : Detail
}
