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

package net.opatry.resume.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.model.Location
import net.opatry.resume.model.Profile
import net.opatry.resume.ui.component.ActionSpacing
import net.opatry.resume.ui.component.HeaderPin
import net.opatry.resume.ui.component.IconLabel
import net.opatry.resume.ui.component.KeywordChips
import net.opatry.resume.ui.component.SectionContent
import net.opatry.resume.ui.component.SheetMargin
import net.opatry.resume.ui.component.fadeWithOverhang
import net.opatry.resume.ui.component.format
import net.opatry.resume.ui.links.ExternalLink

/** Between the name and the location below it. */
internal val LocationGap = 4.dp

/** Below the photo, on the paper that stays in place while the rest scrolls. */
private val PinnedMargin = 10.dp

/** Above the interests: they start another part of the profile. */
internal val InterestsSpacing = 28.dp

@Composable
internal fun ProfileSection(
    profile: Profile,
    pin: HeaderPin,
    reveal: ProfileReveal,
    onOpenLink: (ExternalLink) -> Unit,
    onOpenAbout: () -> Unit,
    onContactOpen: () -> Unit,
) {
    var isContactOpen by rememberSaveable { mutableStateOf(false) }
    val hasContacts = profile.websiteUrl != null || profile.links.isNotEmpty()
    val name = profile.name ?: stringResource(R.string.app_name)

    Box {
        // One selectable area from the name to the interests; the buttons stay out of it.
        SelectionContainer {
            SectionContent(
                title = name,
                listState = pin.listState,
                // Only a clipped photo has to stay: a name alone scrolls away like the title of any section.
                pin = pin.takeIf { profile.pictureUrl != null },
                header = { ProfileHeader(profile, name, reveal) },
            ) {
                profile.label?.let { label ->
                    item {
                        Text(
                            label,
                            Modifier
                                .graphicsLayer { alpha = reveal.item(ProfileItem.JobTitle) }
                                .padding(
                                    start = SheetMargin,
                                    top = if (profile.pictureUrl == null) 4.dp else 18.dp - PinnedMargin,
                                    end = SheetMargin,
                                ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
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
                if (profile.languages.isNotEmpty()) {
                    item {
                        Fact(
                            LucideIcons.Languages,
                            profile.languages.joinToString(" · ") { it.format() },
                            Modifier
                                .graphicsLayer { alpha = reveal.item(ProfileItem.Description) }
                                .padding(start = SheetMargin, top = 4.dp, end = SheetMargin, bottom = 12.dp),
                        )
                    }
                }
                if (hasContacts) {
                    item {
                        DisableSelection {
                            Action(ProfileItem.Button, reveal) {
                                PaperButton(onClick = {
                                    isContactOpen = true
                                    onContactOpen()
                                }) {
                                    Text(stringResource(R.string.follow_me))
                                }
                            }
                        }
                    }
                }
                if (profile.interests.isNotEmpty()) {
                    item { Interests(profile.interests, reveal) }
                }
                item {
                    DisableSelection {
                        Action(ProfileItem.Interests, reveal, Modifier.padding(bottom = ActionSpacing)) {
                            PaperOutlinedButton(onClick = onOpenAbout) {
                                IconLabel(LucideIcons.Info, stringResource(R.string.about_app))
                            }
                        }
                    }
                }
            }
        }
        if (profile.pictureUrl != null) ClipBend(pin, Modifier.fadeWithOverhang(reveal::picture))
    }

    if (isContactOpen) {
        ContactSheet(profile, onOpenLink, onDismiss = { isContactOpen = false })
    }
}

@Composable
private fun Action(
    item: ProfileItem,
    reveal: ProfileReveal,
    modifier: Modifier = Modifier,
    button: @Composable () -> Unit,
) {
    Box(
        modifier
            .graphicsLayer { alpha = reveal.item(item) }
            .fillMaxWidth()
            .padding(start = SheetMargin, top = ActionSpacing, end = SheetMargin),
        contentAlignment = Alignment.Center,
    ) {
        button()
    }
}

@Composable
private fun Interests(interests: List<String>, reveal: ProfileReveal) {
    Column(
        Modifier
            .graphicsLayer { alpha = reveal.item(ProfileItem.Interests) }
            .padding(start = SheetMargin, top = InterestsSpacing, end = SheetMargin, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            stringResource(R.string.outside_work),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        KeywordChips(interests)
    }
}

/** A short line of the profile, told by its icon. */
@Composable
private fun Fact(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val color = MaterialTheme.colorScheme.onSurfaceVariant
        Icon(icon, contentDescription = null, Modifier.size(20.dp), tint = color)
        Text(text, color = color, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ProfileHeader(profile: Profile, name: String, reveal: ProfileReveal) {
    Box {
        val pictureUrl = profile.pictureUrl
        val top = if (pictureUrl == null) 26.dp else 12.dp
        val bottom = if (pictureUrl == null) 0.dp else PinnedMargin
        Box(Modifier.padding(start = SheetMargin, top = top, end = SheetMargin, bottom = bottom)) {
            if (pictureUrl == null) {
                NameAndLocation(name, profile.location, reveal)
            } else {
                PhotoAndName(pictureUrl, name, profile.location, reveal)
            }
        }
        if (pictureUrl != null) {
            ClipLoop(Modifier.fadeWithOverhang(reveal::picture))
        }
    }
}

/** The name stands beside the photo, or below it when its longest word does not fit there, as with a large font. */
@Composable
private fun PhotoAndName(pictureUrl: String, name: String, location: Location?, reveal: ProfileReveal) {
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
                // The clip holds it to the top edge, however tall the text beside it.
                Box(Modifier.align(Alignment.Top)) { photo() }
                // Both lines share their left edge, and stand together in the middle of the room left by the photo.
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    NameAndLocation(name, location, reveal)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(PhotoGap)) {
                photo()
                NameAndLocation(name, location, reveal)
            }
        }
    }
}

@Composable
private fun NameAndLocation(name: String, location: Location?, reveal: ProfileReveal) {
    Column(
        Modifier.graphicsLayer { alpha = reveal.item(ProfileItem.Name) },
        verticalArrangement = Arrangement.spacedBy(LocationGap),
    ) {
        Text(
            name,
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
        )
        location?.let { Fact(LucideIcons.MapPin, it.format()) }
    }
}
