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

import org.junit.Assert.assertEquals
import org.junit.Test

class LinkRouteTest {

    private val browsers = setOf("com.android.chrome", "org.mozilla.firefox")
    private val ownPackage = "net.opatry.resume"

    @Test
    fun `given no app can open the link, when it is opened, then it opens in a custom tab`() {
        // Given
        val handlers = emptyList<String>()

        // When
        val route = linkRouteFor(handlers, browsers, ownPackage)

        // Then
        assertEquals(LinkRoute.CustomTab, route)
    }

    @Test
    fun `given only browsers can open the link, when it is opened, then it opens in a custom tab`() {
        // Given
        val handlers = listOf("com.android.chrome", "org.mozilla.firefox")

        // When
        val route = linkRouteFor(handlers, browsers, ownPackage)

        // Then
        assertEquals(LinkRoute.CustomTab, route)
    }

    @Test
    fun `given this app is the only other match, when the link is opened, then it opens in a custom tab`() {
        // Given
        val handlers = listOf(ownPackage, "com.android.chrome")

        // When
        val route = linkRouteFor(handlers, browsers, ownPackage)

        // Then
        assertEquals(LinkRoute.CustomTab, route)
    }

    @Test
    fun `given the github app can open the link, when it is opened, then the github app opens it`() {
        // Given
        val handlers = listOf("com.android.chrome", "com.github.android")

        // When
        val route = linkRouteFor(handlers, browsers, ownPackage)

        // Then
        assertEquals(LinkRoute.NativeApp(listOf("com.github.android")), route)
    }

    @Test
    fun `given two apps besides a browser can open the link, when it is opened, then both are offered and the browser is not`() {
        // Given
        val handlers = listOf("com.example.first", "com.android.chrome", "com.example.second", "com.example.first")

        // When
        val route = linkRouteFor(handlers, browsers, ownPackage)

        // Then
        assertEquals(LinkRoute.NativeApp(listOf("com.example.first", "com.example.second")), route)
    }
}
