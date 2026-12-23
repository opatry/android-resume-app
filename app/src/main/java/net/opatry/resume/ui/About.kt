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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.opatry.resume.BuildConfig
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.component.PaperclipIndicator
import net.opatry.resume.designsystem.component.StatusMessage
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.model.OpenSourceLibrary
import net.opatry.resume.presentation.credits.CreditsUiState
import net.opatry.resume.presentation.credits.CreditsViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * The app itself: what it is for, how to write to me, where its code is, then the credits, the privacy policy
 * and the developer tools.
 */
@Composable
fun AboutDetail(
    email: String,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
    onCredits: () -> Unit,
    onDeveloper: (() -> Unit)?,
) {
    var isVersionCodeShown by rememberSaveable { mutableStateOf(false) }
    val privacyPolicyUrl = stringResource(R.string.privacy_policy_url)
    DetailList(
        parent = stringResource(R.string.section_profile),
        title = stringResource(R.string.about_app),
        subtitle = if (isVersionCodeShown) {
            stringResource(R.string.about_version_with_code, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
        } else {
            stringResource(R.string.about_version, BuildConfig.VERSION_NAME)
        },
        logo = { DetailIcon(LucideIcons.Info) },
        onBack = onBack,
        // No ripple: the version code is a detail for me, nothing should invite a reader to tap here.
        titleModifier = Modifier.clickable(
            interactionSource = null,
            indication = null,
            onClickLabel = stringResource(R.string.about_version_toggle),
        ) { isVersionCodeShown = !isVersionCodeShown },
    ) {
        item { Purpose() }
        item { AboutActions(email, onOpenLink) }
        item {
            SheetRow(
                position = 0,
                title = stringResource(R.string.about_open_source),
                onClick = onCredits,
                leading = { Icon(LucideIcons.Copyright, contentDescription = null) },
            )
        }
        item {
            SheetRow(
                position = 1,
                title = stringResource(R.string.about_privacy_policy),
                onClick = { onOpenLink(privacyPolicyUrl) },
                leading = { Icon(LucideIcons.ShieldCheck, contentDescription = null) },
                trailing = { Icon(LucideIcons.ExternalLink, contentDescription = null) },
            )
        }
        if (onDeveloper != null) {
            item {
                SheetRow(
                    position = 2,
                    title = stringResource(R.string.about_developer),
                    onClick = onDeveloper,
                    leading = { Icon(LucideIcons.Wrench, contentDescription = null) },
                )
            }
        }
    }
}

@Composable
private fun Purpose() {
    val linkStyles = TextLinkStyles(
        SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline),
    )
    Column(
        Modifier.padding(start = SheetMargin, top = 28.dp, end = SheetMargin),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            AnnotatedString.fromHtml(stringResource(R.string.about_intro_resume), linkStyles),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(stringResource(R.string.about_intro_lab), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun AboutActions(email: String, onOpenLink: (String) -> Unit) {
    val mailSubject = stringResource(R.string.about_mail_subject)
    val githubUrl = stringResource(R.string.github_url)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = SheetMargin, top = 36.dp, end = SheetMargin, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(ActionSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PaperButton(onClick = { onOpenLink("mailto:$email?subject=${Uri.encode(mailSubject)}") }) {
            IconLabel(LucideIcons.Mail, stringResource(R.string.about_write))
        }
        PaperOutlinedButton(onClick = { onOpenLink(githubUrl) }) {
            IconLabel(LucideIcons.Github, stringResource(R.string.about_source))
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
private fun LibraryRow(position: Int, library: OpenSourceLibrary, onOpenLink: (String) -> Unit) {
    val website = library.website
    SheetRow(
        position = position,
        title = library.name,
        supporting = (listOfNotNull(library.version) + library.licenses).joinToString(" · "),
        onClick = { website?.let(onOpenLink) },
        leading = null,
        trailing = if (website == null) null else { { Icon(LucideIcons.ExternalLink, contentDescription = null) } },
    )
}

/** What stands for the logo of a job or a project on a sheet about the app. */
@Composable
internal fun DetailIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, Modifier.size(40.dp))
}
