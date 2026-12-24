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

package net.opatry.resume.ui.developer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.ButtonIcon
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperInitial
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.component.PaperProgressBar
import net.opatry.resume.designsystem.component.PaperSnackbar
import net.opatry.resume.designsystem.component.PaperTabs
import net.opatry.resume.designsystem.component.PaperclipIndicator
import net.opatry.resume.designsystem.component.StatusMessage
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.paper.ModalPaperSheet
import net.opatry.resume.designsystem.paper.PaperBar
import net.opatry.resume.designsystem.paper.PaperBarItem
import net.opatry.resume.designsystem.paper.PaperDialog
import net.opatry.resume.designsystem.paper.PaperDivider
import net.opatry.resume.designsystem.paper.PaperStrip
import net.opatry.resume.designsystem.theme.BrandTint
import net.opatry.resume.ui.component.KeywordChips
import net.opatry.resume.ui.component.LinkedText
import net.opatry.resume.ui.component.SheetMargin

/**
 * The components a screen can place, on one list, for the developer tools. Debug builds only.
 * What holds the screens themselves (sheets, pager, pinned header) is left out: the app shows it everywhere.
 */
fun LazyListScope.designCatalogue() {
    item {
        CatalogueSection(stringResource(R.string.catalogue_buttons)) {
            PaperButton(onClick = {}) { Text(stringResource(R.string.catalogue_button_main)) }
            PaperButton(onClick = {}) {
                ButtonIcon(LucideIcons.Mail)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.catalogue_button_icon))
            }
            PaperButton(onClick = {}, isBusy = true) { Text(stringResource(R.string.catalogue_button_busy)) }
            PaperButton(onClick = {}, enabled = false) { Text(stringResource(R.string.catalogue_button_disabled)) }
            PaperOutlinedButton(onClick = {}) { Text(stringResource(R.string.catalogue_button_secondary)) }
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_snackbar)) {
            PaperSnackbar(
                message = stringResource(R.string.catalogue_snackbar_message),
                icon = LucideIcons.Info,
                actionLabel = stringResource(R.string.catalogue_snackbar_action),
            )
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_dialog)) {
            var isShown by rememberSaveable { mutableStateOf(false) }
            PaperOutlinedButton(onClick = { isShown = true }) { Text(stringResource(R.string.catalogue_dialog_open)) }
            if (isShown) {
                PaperDialog(
                    title = stringResource(R.string.catalogue_dialog_title),
                    text = stringResource(R.string.catalogue_dialog_text),
                    confirmLabel = stringResource(R.string.catalogue_dialog_confirm),
                    onConfirm = {},
                    onDismiss = { isShown = false },
                    dismissLabel = stringResource(R.string.catalogue_dialog_dismiss),
                )
            }
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_modal)) {
            var isShown by rememberSaveable { mutableStateOf(false) }
            PaperOutlinedButton(onClick = { isShown = true }) { Text(stringResource(R.string.catalogue_modal_open)) }
            if (isShown) {
                ModalPaperSheet(onDismiss = { isShown = false }, dismissLabel = stringResource(R.string.close)) {
                    Text(
                        stringResource(R.string.catalogue_modal_text),
                        Modifier.padding(horizontal = SheetMargin),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_status)) {
            // The message fills the screen it stands for: a list gives it no height of its own.
            Box(Modifier.height(240.dp)) {
                StatusMessage(LucideIcons.FileX, stringResource(R.string.catalogue_status_message)) {
                    PaperOutlinedButton(onClick = {}) { Text(stringResource(R.string.catalogue_status_action)) }
                }
            }
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_progress)) {
            PaperProgressBar(progress = 0.4f, contentDescription = stringResource(R.string.catalogue_progress_known))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PaperclipIndicator(contentDescription = null, size = 40.dp)
                Spacer(Modifier.size(12.dp))
                Text(stringResource(R.string.catalogue_progress_unknown), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_bar)) {
            var selected by remember { mutableIntStateOf(0) }
            PaperBar(
                items = listOf(
                    PaperBarItem(stringResource(R.string.catalogue_bar_profile), LucideIcons.IdCard),
                    PaperBarItem(stringResource(R.string.catalogue_bar_work), LucideIcons.Route),
                    PaperBarItem(stringResource(R.string.catalogue_bar_skills), LucideIcons.Shapes),
                ),
                selectedIndex = selected,
                onSelect = { selected = it },
            )
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_tabs)) {
            var selected by remember { mutableIntStateOf(0) }
            PaperTabs(
                titles = listOf(
                    stringResource(R.string.catalogue_bar_profile),
                    stringResource(R.string.catalogue_bar_work),
                ),
                selectedIndex = selected,
                onSelect = { selected = it },
            )
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_strip)) {
            PaperStrip(stringResource(R.string.catalogue_bar_work), isVisible = true)
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_chips)) {
            KeywordChips(
                listOf(
                    stringResource(R.string.catalogue_bar_profile),
                    stringResource(R.string.catalogue_bar_work),
                    stringResource(R.string.catalogue_bar_skills),
                    stringResource(R.string.catalogue_typography),
                    stringResource(R.string.catalogue_colors),
                    stringResource(R.string.catalogue_icons),
                ),
            )
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_typography)) {
            Text(stringResource(R.string.catalogue_type_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.catalogue_type_body), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.catalogue_type_label), style = MaterialTheme.typography.labelLarge)
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_links)) {
            LinkedText(
                stringResource(R.string.catalogue_links_text),
                onOpenLink = {},
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_colors)) {
            val colors = MaterialTheme.colorScheme
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Swatch(colors.primary, stringResource(R.string.catalogue_color_primary))
                Swatch(colors.primaryContainer, stringResource(R.string.catalogue_color_primary_container))
                Swatch(colors.surface, stringResource(R.string.catalogue_color_surface))
                Swatch(colors.inverseSurface, stringResource(R.string.catalogue_color_inverse))
                Swatch(colors.outlineVariant, stringResource(R.string.catalogue_color_outline))
            }
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_tints)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BrandTint.entries.forEach { tint ->
                    val label = when (tint) {
                        BrandTint.Orange -> stringResource(R.string.catalogue_tint_orange)
                        BrandTint.Teal -> stringResource(R.string.catalogue_tint_teal)
                    }
                    Swatch(tint.primary, label)
                }
            }
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_icons)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(LucideIcons.Info, contentDescription = null)
                Icon(LucideIcons.Mail, contentDescription = null)
                Icon(LucideIcons.Github, contentDescription = null)
                Icon(LucideIcons.Bug, contentDescription = null)
                Icon(LucideIcons.Wrench, contentDescription = null)
                Icon(LucideIcons.Briefcase, contentDescription = null)
                Icon(LucideIcons.Copyright, contentDescription = null)
            }
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_dividers)) {
            repeat(3) { position -> PaperDivider(position) }
        }
    }

    item {
        CatalogueSection(stringResource(R.string.catalogue_initials)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Four cuts and three colours: every pair once.
                repeat(12) { position -> PaperInitial(('A' + position).toString(), position, size = 40.dp) }
            }
        }
    }
}

@Composable
private fun CatalogueSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = SheetMargin, top = 28.dp, end = SheetMargin),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        content()
    }
}

@Composable
private fun Swatch(color: Color, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(48.dp)
                .background(color)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant),
        )
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
