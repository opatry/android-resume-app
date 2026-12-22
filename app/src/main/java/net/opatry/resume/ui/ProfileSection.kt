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

package net.opatry.resume.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.paper.ModalPaperSheet
import net.opatry.resume.designsystem.theme.PaperShadow
import net.opatry.resume.model.Profile

private val ClipStart = 58.dp
private val ClipBend = 12.dp

@Composable
fun ProfileSection(profile: Profile, listState: LazyListState, onOpenLink: (String) -> Unit) {
    var isContactOpen by rememberSaveable { mutableStateOf(false) }
    val hasContacts = profile.websiteUrl != null || profile.links.isNotEmpty()
    val name = profile.name ?: stringResource(R.string.app_name)

    Box {
        SectionContent(
            title = name,
            listState = listState,
            header = { ProfileHeader(profile, name) },
        ) {
            profile.summary?.let { summary ->
                item {
                    Text(
                        summary,
                        Modifier.padding(horizontal = SheetMargin, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            if (hasContacts) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SheetMargin, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PaperButton(onClick = { isContactOpen = true }) {
                            Text(stringResource(R.string.get_in_touch))
                        }
                    }
                }
            }
        }
        if (profile.pictureUrl != null) ClipBend(listState)
    }

    if (isContactOpen) {
        ContactSheet(profile, onOpenLink, onDismiss = { isContactOpen = false })
    }
}

@Composable
private fun ProfileHeader(profile: Profile, name: String) {
    Box {
        val top = if (profile.pictureUrl == null) 26.dp else 12.dp
        Column(Modifier.padding(start = SheetMargin, top = top, end = SheetMargin)) {
            profile.pictureUrl?.let { ProfilePhoto(it, Modifier.padding(start = 6.dp, bottom = 20.dp)) }
            Text(name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            profile.label?.let { label ->
                Text(
                    label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        if (profile.pictureUrl != null) {
            // The part of the paperclip in front of the sheet: it scrolls with the photo.
            val ink = MaterialTheme.colorScheme.onSurface
            Canvas(Modifier.offset(x = ClipStart).size(20.dp, 48.dp)) {
                clipRect { drawPath(clipLoop(), ink, style = clipStroke()) }
            }
        }
    }
}

/** A print with a white border, held to the top edge of the sheet by a paperclip. */
@Composable
private fun ProfilePhoto(pictureUrl: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .rotate(-2f)
            .drawBehind { drawRect(PaperShadow, topLeft = Offset(1.5.dp.toPx(), 2.5.dp.toPx())) }
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
            .padding(6.dp)
            .size(76.dp, 88.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Icon(
            LucideIcons.User,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AsyncImage(pictureUrl, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

/**
 * The part of the paperclip above the top edge of the sheet: one leg goes down in front of it, the other one behind.
 * It slips behind the sheet when the photo scrolls away.
 */
@Composable
internal fun ClipBend(listState: LazyListState, isVisible: () -> Boolean = { true }) {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.offset(x = ClipStart, y = -ClipBend).size(20.dp, ClipBend)) {
        if (!isVisible()) return@Canvas
        val hidden = size.height + 2.dp.toPx()
        val scrolled = when (listState.firstVisibleItemIndex) {
            0 -> listState.firstVisibleItemScrollOffset.toFloat().coerceAtMost(hidden)
            else -> hidden
        }
        clipRect(top = -2.dp.toPx()) {
            translate(top = scrolled) { drawPath(clipBend(), ink, style = clipStroke()) }
        }
    }
}

private fun DrawScope.clipStroke() = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)

/** In front of the sheet: from the free end, around the bottom, and up to the edge. */
private fun DrawScope.clipLoop() = Path().apply {
    fun at(value: Float) = value.dp.toPx()
    moveTo(at(18f), at(8f))
    lineTo(at(18f), at(35f))
    cubicTo(at(18f), at(45.6f), at(2f), at(45.6f), at(2f), at(35f))
    lineTo(at(2f), at(-2f))
}

/** Above the edge, where both legs show. */
private fun DrawScope.clipBend() = Path().apply {
    fun at(value: Float) = value.dp.toPx()
    moveTo(at(2f), at(14f))
    lineTo(at(2f), at(8f))
    cubicTo(at(2f), at(0f), at(14f), at(0f), at(14f), at(8f))
    lineTo(at(14f), at(14f))
}

@Composable
private fun ContactSheet(profile: Profile, onOpenLink: (String) -> Unit, onDismiss: () -> Unit) {
    ModalPaperSheet(onDismiss = onDismiss, dismissLabel = stringResource(R.string.dismiss)) {
        Text(
            stringResource(R.string.get_in_touch),
            Modifier
                .padding(horizontal = SheetMargin)
                .padding(bottom = 14.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        Column {
            profile.websiteUrl?.let { website ->
                ContactRow(position = 0, stringResource(R.string.profile_website), LucideIcons.Globe) {
                    onOpenLink(website)
                }
            }
            profile.links.forEachIndexed { index, link ->
                ContactRow(position = index + 1, link.network, socialNetworkIcon(link.network) ?: LucideIcons.Globe) {
                    onOpenLink(link.url)
                }
            }
        }
    }
}

@Composable
private fun ContactRow(position: Int, label: String, icon: ImageVector, onClick: () -> Unit) {
    SheetRow(
        position = position,
        title = label,
        onClick = onClick,
        leading = { Icon(icon, contentDescription = null) },
        trailing = { Icon(LucideIcons.ExternalLink, contentDescription = null) },
    )
}
