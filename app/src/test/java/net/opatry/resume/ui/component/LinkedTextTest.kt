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

package net.opatry.resume.ui.component

import androidx.compose.ui.text.LinkAnnotation
import org.junit.Assert.assertEquals
import net.opatry.resume.diagnostics.AnalyticsEvent.LinkOpen.LinkKind
import net.opatry.resume.ui.links.ExternalLink
import org.junit.Test

class LinkedTextTest {

    @Test
    fun `given a bare domain in a sentence, when it is tapped, then the site opens over https`() {
        // Given
        val opened = mutableListOf<ExternalLink>()
        val text = "The app of example.com, for hikers.".withLinks(listOf(11..21), styles = null) { opened += it }

        // When
        val link = text.getLinkAnnotations(0, text.length).single()
        val clickable = link.item as LinkAnnotation.Clickable
        clickable.linkInteractionListener?.onClick(clickable)

        // Then
        assertEquals(listOf(ExternalLink("https://example.com", LinkKind.Website)), opened)
        assertEquals("example.com", text.text.substring(link.start, link.end))
    }

    @Test
    fun `given an address written in full, when it is tapped, then it opens as written`() {
        // Given
        val opened = mutableListOf<ExternalLink>()
        val text = "http://example.com/a".withLinks(listOf(0..19), styles = null) { opened += it }

        // When
        val clickable = text.getLinkAnnotations(0, text.length).single().item as LinkAnnotation.Clickable
        clickable.linkInteractionListener?.onClick(clickable)

        // Then
        assertEquals(listOf(ExternalLink("http://example.com/a", LinkKind.Website)), opened)
    }

    @Test
    fun `given an address that ends a sentence, when it is tapped, then the full stop is not part of it`() {
        // Given
        val opened = mutableListOf<ExternalLink>()
        val text = "See https://example.com/a.".withLinks(listOf(4..25), styles = null) { opened += it }

        // When
        val link = text.getLinkAnnotations(0, text.length).single()
        val clickable = link.item as LinkAnnotation.Clickable
        clickable.linkInteractionListener?.onClick(clickable)

        // Then
        assertEquals(listOf(ExternalLink("https://example.com/a", LinkKind.Website)), opened)
        assertEquals("https://example.com/a", text.text.substring(link.start, link.end))
    }

    @Test
    fun `given a text without address, when it is shown, then nothing in it can be tapped`() {
        // Given
        val sentence = "Kotlin, Jetpack Compose"

        // When
        val text = sentence.withLinks(emptyList(), styles = null) { error("No link expected") }

        // Then
        assertEquals("Kotlin, Jetpack Compose", text.text)
        assertEquals(0, text.getLinkAnnotations(0, text.length).size)
    }

    @Test
    fun `given links and lines next to each other, when underlining them, then neighbours never lean the same way`() {
        // When
        val firstLink = List(3) { line -> penDirection(link = 0, line) }
        val secondLink = List(3) { line -> penDirection(link = 1, line) }

        // Then
        assertEquals(listOf(1, -1, 1), firstLink)
        assertEquals(listOf(-1, 1, -1), secondLink)
    }
}
