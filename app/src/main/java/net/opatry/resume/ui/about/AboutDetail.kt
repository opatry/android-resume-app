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

package net.opatry.resume.ui.about

import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import net.opatry.resume.BuildConfig
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.paper.ModalPaperSheet
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.theme.Motion
import net.opatry.resume.model.AppLanguage
import net.opatry.resume.ui.component.ActionSpacing
import net.opatry.resume.ui.component.DetailIcon
import net.opatry.resume.ui.component.DetailList
import net.opatry.resume.ui.component.IconLabel
import net.opatry.resume.ui.component.LinkedText
import net.opatry.resume.ui.component.SheetMargin
import net.opatry.resume.ui.component.SheetRow
import net.opatry.resume.ui.component.paperLinkStyles

/**
 * The app itself: what it is for, how to write to me, where its code is, then the language, the privacy policy, the
 * credits and the developer tools.
 *
 * [language] is null when the system cannot keep a language for this app, so the choice is not offered.
 */
@Composable
fun AboutDetail(
    email: String,
    language: AppLanguage?,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onCredits: () -> Unit,
    onDeveloper: (() -> Unit)?,
    updateTrace: List<String> = emptyList(),
) {
    var isVersionCodeShown by rememberSaveable { mutableStateOf(false) }
    var isLanguageChoiceShown by rememberSaveable { mutableStateOf(false) }
    val privacyPolicyUrl = stringResource(R.string.privacy_policy_url)
    DetailList(
        parent = stringResource(R.string.section_profile),
        title = stringResource(R.string.about_app),
        // The name stays put: the code only fades in after it, so the subtitle never moves.
        subtitle = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
        logo = { DetailIcon(LucideIcons.Info) },
        onBack = onBack,
        // No ripple: the version code is a detail for me, nothing should invite a reader to tap here.
        titleModifier = Modifier.clickable(
            interactionSource = null,
            indication = null,
            onClickLabel = stringResource(R.string.about_version_toggle),
        ) { isVersionCodeShown = !isVersionCodeShown },
        subtitleSuffix = { TypedVersionCode(BuildConfig.VERSION_CODE, isVersionCodeShown) },
    ) {
        item { Purpose() }
        item { UpdateTrace(updateTrace) }
        item { AboutActions(email, onOpenLink) }
        if (language != null) {
            item {
                SheetRow(
                    position = 0,
                    title = stringResource(R.string.about_language),
                    onClick = { isLanguageChoiceShown = true },
                    leading = { Icon(LucideIcons.Globe, contentDescription = null) },
                    trailing = { Text(stringResource(languageLabel(language))) },
                )
            }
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
        item {
            SheetRow(
                position = 2,
                title = stringResource(R.string.about_open_source),
                onClick = onCredits,
                leading = { Icon(LucideIcons.Copyright, contentDescription = null) },
            )
        }
        if (onDeveloper != null) {
            item {
                SheetRow(
                    position = 3,
                    title = stringResource(R.string.about_developer),
                    onClick = onDeveloper,
                    leading = { Icon(LucideIcons.Wrench, contentDescription = null) },
                )
            }
        }
    }

    if (isLanguageChoiceShown && language != null) {
        LanguageChoice(
            selected = language,
            onSelect = {
                isLanguageChoiceShown = false
                onLanguageSelected(it)
            },
            onDismiss = { isLanguageChoiceShown = false },
        )
    }
}

/**
 * The version code typed after the version name, one character at a time, and deleted the same way: the name
 * never moves, only the end of the line grows and shrinks.
 */
@Composable
private fun TypedVersionCode(code: Int, visible: Boolean) {
    val suffix = stringResource(R.string.about_version_code, code)
    val typedCount by animateIntAsState(
        targetValue = if (visible) suffix.length else 0,
        animationSpec = tween(durationMillis = suffix.length * Motion.TYPE_CHAR_MS, easing = LinearEasing),
        label = "versionCodeTyping",
    )
    Text(
        suffix.take(typedCount),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun LanguageChoice(selected: AppLanguage, onSelect: (AppLanguage) -> Unit, onDismiss: () -> Unit) {
    ModalPaperSheet(onDismiss = onDismiss, dismissLabel = stringResource(R.string.close)) {
        Text(
            stringResource(R.string.about_language),
            Modifier
                .padding(horizontal = SheetMargin)
                .padding(bottom = 14.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        Column {
            AppLanguage.entries.forEachIndexed { index, option ->
                SheetRow(
                    position = index,
                    title = stringResource(languageLabel(option)),
                    onClick = { onSelect(option) },
                    // A spacer keeps the titles aligned on the rows that are not selected.
                    leading = {
                        if (option == selected) {
                            Icon(LucideIcons.CircleCheck, contentDescription = null)
                        } else {
                            Spacer(Modifier.size(24.dp))
                        }
                    },
                )
            }
        }
    }
}

private fun languageLabel(language: AppLanguage): Int = when (language) {
    AppLanguage.FollowSystem -> R.string.about_language_system
    AppLanguage.English -> R.string.about_language_english
    AppLanguage.French -> R.string.about_language_french
}

@Composable
private fun Purpose() {
    SelectionContainer {
        Column(
            Modifier.padding(start = SheetMargin, top = 28.dp, end = SheetMargin),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LinkedText(
                AnnotatedString.fromHtml(stringResource(R.string.about_intro_resume), paperLinkStyles()),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(stringResource(R.string.about_intro_lab), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun UpdateTrace(lines: List<String>) {
    SelectionContainer {
        Column(
            Modifier.padding(start = SheetMargin, top = 28.dp, end = SheetMargin),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.about_update_trace), style = MaterialTheme.typography.titleMedium)
            lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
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
