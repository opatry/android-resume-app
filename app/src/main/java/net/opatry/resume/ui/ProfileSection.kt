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

import android.animation.ValueAnimator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.paper.ModalPaperSheet
import net.opatry.resume.designsystem.theme.Motion
import net.opatry.resume.designsystem.theme.PaperShadow
import net.opatry.resume.model.Profile

internal val PhotoGap = 16.dp

/** Where the paperclip crosses the top edge of the sheet: the middle of the photo. It leans right, clear of the face. */
private val ClipCrossing = 78.dp
private const val CLIP_ANGLE = -38f

/** How far the paperclip reaches around its crossing point: sideways, above the edge and below it. */
private val ClipReach = 48.dp
private val ClipBend = 13.dp
private val ClipLoop = 48.dp

@Composable
internal fun ProfileSection(
    profile: Profile,
    listState: LazyListState,
    reveal: ProfileReveal,
    onOpenLink: (String) -> Unit,
    onOpenAbout: () -> Unit,
) {
    var isContactOpen by rememberSaveable { mutableStateOf(false) }
    val hasContacts = profile.websiteUrl != null || profile.links.isNotEmpty()
    val name = profile.name ?: stringResource(R.string.app_name)

    Box {
        SectionContent(
            title = name,
            listState = listState,
            header = { ProfileHeader(profile, name, reveal) },
        ) {
            profile.summary?.let { summary ->
                item {
                    Text(
                        summary,
                        Modifier
                            .graphicsLayer { alpha = reveal.item(ProfileItem.Description) }
                            .padding(horizontal = SheetMargin, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            if (hasContacts) {
                item {
                    Box(
                        Modifier
                            .graphicsLayer { alpha = reveal.item(ProfileItem.Button) }
                            .fillMaxWidth()
                            .padding(start = SheetMargin, top = 4.dp, end = SheetMargin, bottom = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PaperButton(onClick = { isContactOpen = true }) {
                            Text(stringResource(R.string.get_in_touch))
                        }
                    }
                }
            }
            item {
                Box(
                    Modifier
                        .graphicsLayer { alpha = reveal.item(ProfileItem.Button) }
                        .fillMaxWidth()
                        .padding(start = SheetMargin, top = 4.dp, end = SheetMargin, bottom = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PaperOutlinedButton(onClick = onOpenAbout) {
                        Icon(LucideIcons.Info, contentDescription = null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.about_app))
                    }
                }
            }
        }
        if (profile.pictureUrl != null) ClipBend(listState, Modifier.fadeWithOverhang(reveal::picture))
    }

    if (isContactOpen) {
        ContactSheet(profile, onOpenLink, onDismiss = { isContactOpen = false })
    }
}

@Composable
private fun ProfileHeader(profile: Profile, name: String, reveal: ProfileReveal) {
    Box {
        val pictureUrl = profile.pictureUrl
        val top = if (pictureUrl == null) 26.dp else 12.dp
        Column(Modifier.padding(start = SheetMargin, top = top, end = SheetMargin)) {
            if (pictureUrl == null) {
                ProfileName(name, reveal)
            } else {
                PhotoAndName(pictureUrl, name, reveal)
            }
            profile.label?.let { label ->
                Text(
                    label,
                    Modifier
                        .graphicsLayer { alpha = reveal.item(ProfileItem.JobTitle) }
                        .padding(top = if (pictureUrl == null) 4.dp else 18.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
        if (pictureUrl != null) {
            ClipLoop(Modifier.fadeWithOverhang(reveal::picture))
        }
    }
}

/** The name stands beside the photo, or below it when its longest word does not fit there, as with a large font. */
@Composable
private fun PhotoAndName(pictureUrl: String, name: String, reveal: ProfileReveal) {
    val style = MaterialTheme.typography.headlineLarge
    val textMeasurer = rememberTextMeasurer()
    val longestWord = remember(name, style, textMeasurer) {
        textMeasurer.measure(name, style).multiParagraph.intrinsics.minIntrinsicWidth
    }

    BoxWithConstraints {
        val photo = @Composable {
            ProfilePhoto(
                pictureUrl,
                Modifier
                    .fadeWithOverhang(reveal::picture)
                    .padding(start = 6.dp),
            )
        }
        val besidePhoto = maxWidth - 6.dp - PhotoSize.width - PhotoGap
        if (longestWord <= with(LocalDensity.current) { besidePhoto.toPx() }) {
            // Not aligned to the top: the top right corner of the sheet has to stay blank.
            Row(
                horizontalArrangement = Arrangement.spacedBy(PhotoGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                photo()
                ProfileName(name, reveal, Modifier.weight(1f), TextAlign.Center)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(PhotoGap)) {
                photo()
                ProfileName(name, reveal)
            }
        }
    }
}

@Composable
private fun ProfileName(
    name: String,
    reveal: ProfileReveal,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
) {
    Text(
        name,
        modifier
            .graphicsLayer { alpha = reveal.item(ProfileItem.Name) }
            .semantics { heading() },
        textAlign = textAlign,
        style = MaterialTheme.typography.headlineLarge,
    )
}

private val PhotoBorder = 6.dp
private val PhotoSize = DpSize(76.dp + PhotoBorder * 2, 88.dp + PhotoBorder * 2)

/** A print with a white border, held to the top edge of the sheet by a paperclip. */
@Composable
internal fun PhotoPrint(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .rotate(-2f)
            .drawBehind { drawRect(PaperShadow, topLeft = Offset(1.5.dp.toPx(), 2.5.dp.toPx())) }
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
            .size(PhotoSize)
            .padding(PhotoBorder),
        content = content,
    )
}

@Composable
private fun ProfilePhoto(pictureUrl: String, modifier: Modifier = Modifier) {
    PhotoPrint(modifier) {
        PhotoPlaceholder(Modifier.fillMaxSize())
        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current)
                .data(pictureUrl)
                // Coil does not follow the animation setting of the device.
                .crossfade(if (ValueAnimator.areAnimatorsEnabled()) Motion.PHOTO_FADE_MS else 0)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

/** The part of the paperclip in front of the sheet: it scrolls with the photo. */
@Composable
internal fun ClipLoop(modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(modifier.offset(x = ClipCrossing - ClipReach).size(ClipReach * 2, ClipLoop)) {
        clipRect { drawClip(clipLoop(), ink, edge = 0f) }
    }
}

/**
 * The part of the paperclip above the top edge of the sheet: one leg goes down in front of it, the other one behind.
 * It slips behind the sheet when the photo scrolls away.
 */
@Composable
internal fun ClipBend(listState: LazyListState, modifier: Modifier = Modifier, isVisible: () -> Boolean = { true }) {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(modifier.offset(x = ClipCrossing - ClipReach, y = -ClipBend).size(ClipReach * 2, ClipBend)) {
        if (!isVisible()) return@Canvas
        val hidden = size.height + 2.dp.toPx()
        val scrolled = when (listState.firstVisibleItemIndex) {
            0 -> listState.firstVisibleItemScrollOffset.toFloat().coerceAtMost(hidden)
            else -> hidden
        }
        clipRect(top = -2.dp.toPx()) {
            translate(top = scrolled) { drawClip(clipBend(), ink, edge = size.height) }
        }
    }
}

/** Both parts lean around the same point of the [edge], so that they meet there. The caller cuts them at the edge. */
private fun DrawScope.drawClip(path: Path, ink: Color, edge: Float) {
    translate(left = center.x, top = edge) {
        rotate(CLIP_ANGLE, pivot = Offset.Zero) {
            drawPath(path, ink, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

/** In front of the sheet: from the free end, around the bottom, and up past the edge. Drawn from the crossing point. */
private fun DrawScope.clipLoop() = Path().apply {
    fun at(value: Float) = value.dp.toPx()
    moveTo(at(10f), at(14f))
    lineTo(at(10f), at(32f))
    cubicTo(at(10f), at(42.6f), at(-6f), at(42.6f), at(-6f), at(32f))
    lineTo(at(-6f), at(-6f))
}

/** Above the edge, where both legs show. Drawn from the crossing point. */
private fun DrawScope.clipBend() = Path().apply {
    fun at(value: Float) = value.dp.toPx()
    moveTo(at(-6f), at(6f))
    lineTo(at(-6f), at(-5f))
    cubicTo(at(-6f), at(-13f), at(6f), at(-13f), at(6f), at(-5f))
    lineTo(at(6f), at(10f))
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
