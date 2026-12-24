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

import android.text.SpannableString
import android.text.style.URLSpan
import android.text.util.Linkify
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration

/** The web addresses of [text] open on tap, whether written in full or as a bare domain such as "example.com". */
@Composable
internal fun LinkedText(text: String, onOpenLink: (String) -> Unit, style: TextStyle) {
    val linkColor = MaterialTheme.colorScheme.primary
    val linked = remember(text, linkColor, onOpenLink) {
        val styles = TextLinkStyles(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline))
        text.withLinks(webAddresses(text), styles, onOpenLink)
    }
    Text(linked, style = style)
}

/** Found by the platform, which knows the real top-level domains: "node.js" is not an address. */
private fun webAddresses(text: String): List<IntRange> {
    val spannable = SpannableString(text)
    Linkify.addLinks(spannable, Linkify.WEB_URLS)
    return spannable.getSpans(0, spannable.length, URLSpan::class.java)
        .map { spannable.getSpanStart(it) until spannable.getSpanEnd(it) }
        .sortedBy { it.first }
}

internal fun String.withLinks(
    addresses: List<IntRange>,
    styles: TextLinkStyles?,
    onOpenLink: (String) -> Unit,
): AnnotatedString = buildAnnotatedString {
    append(this@withLinks)
    addresses.forEach { range ->
        val url = webUrl(substring(range))
        addLink(LinkAnnotation.Clickable(url, styles) { onOpenLink(url) }, range.first, range.last + 1)
    }
}

/** A bare domain opens over https: the platform would pick http. */
private fun webUrl(address: String): String = if ("://" in address) address else "https://$address"
