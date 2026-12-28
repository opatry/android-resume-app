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

package net.opatry.resume.ui.credits

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperclipIndicator
import net.opatry.resume.designsystem.component.StatusMessage
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.model.OpenSourceLibrary
import net.opatry.resume.presentation.credits.CreditsUiState
import net.opatry.resume.presentation.credits.CreditsViewModel
import net.opatry.resume.ui.component.DetailIcon
import net.opatry.resume.ui.component.DetailList
import net.opatry.resume.ui.component.SheetMargin
import net.opatry.resume.ui.component.SheetRow
import org.koin.androidx.compose.koinViewModel
import net.opatry.resume.ui.links.ExternalLink
import net.opatry.resume.diagnostics.AnalyticsEvent.LinkOpen.LinkKind

/** The open source credits, read once when the sheet opens. */
@Composable
fun CreditsDetail(
    onBack: () -> Unit,
    onOpenLink: (ExternalLink) -> Unit,
    viewModel: CreditsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.loadCredits() }
    CreditsContent(uiState, onBack, onOpenLink, onRetry = viewModel::loadCredits)
}

@Composable
internal fun CreditsContent(
    uiState: CreditsUiState,
    onBack: () -> Unit,
    onOpenLink: (ExternalLink) -> Unit,
    onRetry: () -> Unit,
) {
    DetailList(
        parent = stringResource(R.string.about_app),
        title = stringResource(R.string.about_open_source),
        subtitle = stringResource(R.string.about_open_source_intro),
        logo = { DetailIcon(LucideIcons.Copyright) },
        onBack = onBack,
    ) {
        when (uiState) {
            CreditsUiState.Idle, CreditsUiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                    PaperclipIndicator(contentDescription = null, size = 24.dp, strokeWidth = 1.75.dp)
                }
            }

            CreditsUiState.Error -> item {
                // The message scrolls on its own, so it needs a height of its own inside this list.
                Box(Modifier.fillParentMaxHeight(0.6f)) {
                    StatusMessage(LucideIcons.FileWarning, stringResource(R.string.credits_error)) {
                        PaperButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
                    }
                }
            }

            is CreditsUiState.Ready -> uiState.groups.forEach { group ->
                item { ProviderLabel(group.provider ?: stringResource(R.string.credits_other)) }
                itemsIndexed(group.libraries) { index, library -> LibraryRow(index, library, onOpenLink) }
            }
        }
    }
}

@Composable
private fun ProviderLabel(provider: String) {
    Text(
        provider,
        Modifier
            .padding(start = SheetMargin, top = 32.dp, end = SheetMargin, bottom = 8.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun LibraryRow(position: Int, library: OpenSourceLibrary, onOpenLink: (ExternalLink) -> Unit) {
    val website = library.website
    SheetRow(
        position = position,
        title = library.name,
        supporting = (listOfNotNull(library.version) + library.licenses).joinToString(" · "),
        onClick = { website?.let { onOpenLink(ExternalLink(it, LinkKind.Library)) } },
        leading = null,
        trailing = if (website == null) null else { { Icon(LucideIcons.ExternalLink, contentDescription = null) } },
    )
}
