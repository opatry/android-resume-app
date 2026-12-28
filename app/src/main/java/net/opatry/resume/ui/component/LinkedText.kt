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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import net.opatry.resume.ui.links.ExternalLink
import net.opatry.resume.diagnostics.AnalyticsEvent.LinkOpen.LinkKind

private val PenWidth = 1.75.dp

/** How far each end of a stroke is from level. */
private val PenSlant = 0.5.dp

/** Under the baseline, in parts of the font size: clear of the tail of a "g". */
private const val PEN_DEPTH = 0.3f

/** The web addresses of [text] open on tap, whether written in full or as a bare domain such as "example.com". */
@Composable
internal fun LinkedText(text: String, onOpenLink: (ExternalLink) -> Unit, style: TextStyle) {
    val linkStyles = paperLinkStyles()
    val linked = remember(text, linkStyles, onOpenLink) {
        text.withLinks(webAddresses(text), linkStyles, onOpenLink)
    }
    LinkedText(linked, style)
}

/** Underlines each link of [text] with a stroke of the pen. The links take their colours from [paperLinkStyles]. */
@Composable
internal fun LinkedText(text: AnnotatedString, style: TextStyle) {
    val ink = MaterialTheme.colorScheme.primary
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text,
        // Over the text: the highlighter of a pressed link would cover a stroke drawn behind.
        Modifier.drawWithContent {
            drawContent()
            layout?.let { drawPenStrokes(it, ink) }
        },
        style = style,
        onTextLayout = { layout = it },
    )
}

/** Colours of a link: the ink of the tie, and a highlighter while it is pressed. */
@Composable
internal fun paperLinkStyles(): TextLinkStyles {
    val colors = MaterialTheme.colorScheme
    return TextLinkStyles(
        style = SpanStyle(color = colors.primary),
        pressedStyle = SpanStyle(color = colors.onPrimaryContainer, background = colors.primaryContainer),
    )
}

private fun DrawScope.drawPenStrokes(layout: TextLayoutResult, ink: Color) {
    val text = layout.layoutInput.text
    val depth = layout.layoutInput.style.fontSize.toPx() * PEN_DEPTH
    text.getLinkAnnotations(0, text.length).forEachIndexed { index, link ->
        val firstLine = layout.getLineForOffset(link.start)
        for (line in firstLine..layout.getLineForOffset(link.end - 1)) {
            val first = maxOf(link.start, layout.getLineStart(line))
            val last = minOf(link.end, layout.getLineEnd(line, visibleEnd = true)) - 1
            val y = layout.getLineBaseline(line) + depth
            val slant = PenSlant.toPx() * penDirection(index, line - firstLine)
            drawLine(
                ink,
                start = Offset(layout.getBoundingBox(first).left, y - slant),
                end = Offset(layout.getBoundingBox(last).right, y + slant),
                strokeWidth = PenWidth.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/** Falling (1) or rising (-1) from left to right, by place only: a stroke never changes, and never leans like the one before it. */
internal fun penDirection(link: Int, line: Int): Int = if ((link + line) % 2 == 0) 1 else -1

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
    onOpenLink: (ExternalLink) -> Unit,
): AnnotatedString = buildAnnotatedString {
    append(this@withLinks)
    addresses.forEach { range ->
        // The platform takes the full stop of a sentence for the end of a path.
        val address = substring(range).trimEnd('.', ',', ';', ':', '!', '?')
        val url = webUrl(address)
        addLink(LinkAnnotation.Clickable(url, styles) { onOpenLink(ExternalLink(url, LinkKind.Website)) }, range.first, range.first + address.length)
    }
}

/** A bare domain opens over https: the platform would pick http. */
private fun webUrl(address: String): String = if ("://" in address) address else "https://$address"
