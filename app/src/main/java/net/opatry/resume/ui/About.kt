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

package net.opatry.resume.ui

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.opatry.resume.BuildConfig
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.component.PaperclipIndicator
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.model.OpenSourceLibrary
import net.opatry.resume.presentation.credits.CreditsUiState
import net.opatry.resume.presentation.credits.CreditsViewModel
import org.koin.androidx.compose.koinViewModel

/** The app itself: what it is, where its code is, how to write to me, then the credits and the developer tools. */
@Composable
fun AboutDetail(
    email: String,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
    onCredits: () -> Unit,
    onDeveloper: (() -> Unit)?,
) {
    DetailContent(
        parent = stringResource(R.string.section_profile),
        title = stringResource(R.string.about_app),
        subtitle = stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
        logo = { AboutLogo() },
        summary = stringResource(R.string.about_intro),
        highlights = emptyList(),
        onBack = onBack,
        onOpenLink = onOpenLink,
    ) {
        val mailSubject = stringResource(R.string.about_mail_subject)
        PaperButton(
            onClick = { onOpenLink("mailto:$email?subject=${Uri.encode(mailSubject)}") },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Icon(LucideIcons.Mail, contentDescription = null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.about_write))
        }
        val githubUrl = stringResource(R.string.github_url)
        PaperOutlinedButton(
            onClick = { onOpenLink(githubUrl) },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Icon(LucideIcons.Github, contentDescription = null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.about_source))
        }
        SheetRow(position = 0, title = stringResource(R.string.about_open_source), onClick = onCredits)
        onDeveloper?.let { open ->
            SheetRow(
                position = 1,
                title = stringResource(R.string.about_developer),
                onClick = open,
                leading = { Icon(LucideIcons.Wrench, contentDescription = null) },
            )
        }
    }
}

/** The open source credits, read once when the sheet opens. */
@Composable
fun CreditsDetail(
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
    viewModel: CreditsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.loadCredits() }
    CreditsContent(uiState, onBack, onOpenLink, onRetry = viewModel::loadCredits)
}

@Composable
private fun CreditsContent(
    uiState: CreditsUiState,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
    onRetry: () -> Unit,
) {
    DetailContent(
        parent = stringResource(R.string.about_app),
        title = stringResource(R.string.about_open_source),
        subtitle = stringResource(R.string.about_open_source_intro),
        logo = { AboutLogo() },
        summary = null,
        highlights = emptyList(),
        onBack = onBack,
        onOpenLink = onOpenLink,
    ) {
        when (uiState) {
            CreditsUiState.Idle, CreditsUiState.Loading -> Box(
                Modifier.fillMaxWidth().padding(vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                PaperclipIndicator(contentDescription = null, size = 24.dp, strokeWidth = 1.75.dp)
            }

            CreditsUiState.Error -> StatusMessage(LucideIcons.FileWarning, stringResource(R.string.credits_error)) {
                PaperButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }

            is CreditsUiState.Ready -> Column {
                uiState.libraries.forEachIndexed { index, library ->
                    LibraryRow(index, library, onOpenLink)
                }
            }
        }
    }
}

@Composable
private fun LibraryRow(position: Int, library: OpenSourceLibrary, onOpenLink: (String) -> Unit) {
    val website = library.website
    SheetRow(
        position = position,
        title = library.name,
        supporting = listOfNotNull(library.provider, library.version, library.licenses.joinToString())
            .filter { it.isNotBlank() }
            .joinToString(" · ")
            .takeIf { it.isNotEmpty() },
        onClick = { website?.let(onOpenLink) },
        trailing = if (website == null) null else { { Icon(LucideIcons.ExternalLink, contentDescription = null) } },
    )
}

@Composable
private fun AboutLogo() {
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Icon(LucideIcons.Info, contentDescription = null, Modifier.size(40.dp))
    }
}
