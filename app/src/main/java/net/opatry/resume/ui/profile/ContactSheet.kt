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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.paper.ModalPaperSheet
import net.opatry.resume.model.Profile
import net.opatry.resume.ui.component.SheetMargin
import net.opatry.resume.ui.component.SheetRow
import net.opatry.resume.ui.component.socialNetworkIcon
import net.opatry.resume.ui.links.ExternalLink
import net.opatry.resume.diagnostics.AnalyticsEvent.LinkOpen.LinkKind

@Composable
internal fun ContactSheet(profile: Profile, onOpenLink: (ExternalLink) -> Unit, onDismiss: () -> Unit) {
    ModalPaperSheet(onDismiss = onDismiss, dismissLabel = stringResource(R.string.close)) {
        Text(
            stringResource(R.string.find_me_online),
            Modifier
                .padding(horizontal = SheetMargin)
                .padding(bottom = 14.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        Column {
            profile.links.forEachIndexed { index, link ->
                ContactRow(position = index, link.network, socialNetworkIcon(link.network) ?: LucideIcons.Globe) {
                    onOpenLink(ExternalLink(link.url, LinkKind.Social, network = link.network))
                }
            }
            profile.websiteUrl?.let { website ->
                ContactRow(
                    position = profile.links.size,
                    label = stringResource(R.string.profile_website),
                    icon = LucideIcons.Globe,
                ) {
                    onOpenLink(ExternalLink(website, LinkKind.Website))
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
