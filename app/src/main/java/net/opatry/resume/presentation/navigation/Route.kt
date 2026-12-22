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
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * Keys of the resume back stack. The stack is Home (the section list), then at most one section, then at most
 * one detail. Keys hold only primitives, so the stack survives process death.
 */
@Serializable
sealed interface Route : NavKey {
    /** The section list. */
    @Serializable
    data object Home : Route

    @Serializable
    data object Profile : Route

    @Serializable
    data object Work : Route

    @Serializable
    data object Projects : Route

    @Serializable
    data object Skills : Route

    /** A job of the [Work] section, by its position in the resume. */
    @Serializable
    data class Job(val index: Int) : Route

    /** A project of the [Projects] section, by its position in the resume. */
    @Serializable
    data class Project(val index: Int) : Route
}

/** Lets the saved back stack be read back: NavKey is an open interface, so its subclasses are listed here. */
val routesSerializersModule: SerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(Route.Home.serializer())
        subclass(Route.Profile.serializer())
        subclass(Route.Work.serializer())
        subclass(Route.Projects.serializer())
        subclass(Route.Skills.serializer())
        subclass(Route.Job.serializer())
        subclass(Route.Project.serializer())
    }
}
