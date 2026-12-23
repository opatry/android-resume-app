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

package net.opatry.resume.presentation.links

/** How a web link is opened: by an app that owns it, or in a browser tab over this app. */
sealed interface LinkRoute {
    data object CustomTab : LinkRoute
    data class NativeApp(val packages: List<String>) : LinkRoute
}

/**
 * The apps that can open a link, by package, are [handlers]. A browser is not an app that owns the link, and this
 * app is not a target for it either: when no other app is left, the link opens in a Custom Tab.
 */
fun linkRouteFor(handlers: List<String>, browsers: Set<String>, ownPackage: String): LinkRoute {
    val apps = handlers.filter { it !in browsers && it != ownPackage }.distinct()
    return if (apps.isEmpty()) LinkRoute.CustomTab else LinkRoute.NativeApp(apps)
}
