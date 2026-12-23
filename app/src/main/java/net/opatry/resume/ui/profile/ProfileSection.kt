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
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.model.Profile
import net.opatry.resume.ui.component.ActionSpacing
import net.opatry.resume.ui.component.IconLabel
import net.opatry.resume.ui.component.SectionContent
import net.opatry.resume.ui.component.SheetMargin
import net.opatry.resume.ui.component.fadeWithOverhang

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
            item {
                Column(
                    Modifier
                        .graphicsLayer { alpha = reveal.item(ProfileItem.Button) }
                        .fillMaxWidth()
                        .padding(start = SheetMargin, top = ActionSpacing, end = SheetMargin, bottom = ActionSpacing),
                    verticalArrangement = Arrangement.spacedBy(ActionSpacing),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (hasContacts) {
                        PaperButton(onClick = { isContactOpen = true }) {
                            Text(stringResource(R.string.get_in_touch))
                        }
                    }
                    PaperOutlinedButton(onClick = onOpenAbout) {
                        IconLabel(LucideIcons.Info, stringResource(R.string.about_app))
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
