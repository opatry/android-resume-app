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

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperTabs
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.presentation.developer.DeveloperViewModel
import net.opatry.resume.ui.component.DetailIcon
import net.opatry.resume.ui.component.DetailList
import net.opatry.resume.ui.component.SheetMargin
import org.koin.androidx.compose.koinViewModel

/** The developer tools, in debug builds only: the release build never opens this sheet. */
@Composable
fun DeveloperDetail(onBack: () -> Unit, viewModel: DeveloperViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.loadTools() }
    var tab by rememberSaveable { mutableIntStateOf(TOOLING) }

    DetailList(
        parent = stringResource(R.string.about_app),
        title = stringResource(R.string.about_developer),
        subtitle = "",
        logo = { DetailIcon(LucideIcons.Wrench) },
        onBack = onBack,
    ) {
        item {
            PaperTabs(
                titles = listOf(
                    stringResource(R.string.developer_tab_tooling),
                    stringResource(R.string.developer_tab_design_system),
                ),
                selectedIndex = tab,
                onSelect = { tab = it },
                modifier = Modifier.padding(start = SheetMargin, top = 16.dp, end = SheetMargin),
            )
        }
        if (tab == TOOLING) {
            developerTooling(uiState, viewModel::selectAnswer, viewModel::resetSavedResume)
        } else {
            designCatalogue()
        }
    }
}

private const val TOOLING = 0
