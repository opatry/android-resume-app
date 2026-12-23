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

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import net.opatry.resume.R
import net.opatry.resume.data.MockAnswer
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.presentation.developer.DeveloperUiState
import net.opatry.resume.ui.component.SheetMargin

fun LazyListScope.developerTooling(
    uiState: DeveloperUiState,
    onSelectAnswer: (MockAnswer) -> Unit,
    onResetSavedResume: () -> Unit,
) {
    when (uiState) {
        // Reading two files: too short a wait to show.
        DeveloperUiState.Loading -> Unit
        is DeveloperUiState.Ready -> item {
            val context = LocalContext.current
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = SheetMargin, top = 28.dp, end = SheetMargin),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Heading(R.string.developer_answer_title)
                Column(Modifier.selectableGroup()) {
                    MockAnswer.entries.forEach { answer ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = answer == uiState.answer,
                                    role = Role.RadioButton,
                                    onClick = { onSelectAnswer(answer) },
                                )
                                .heightIn(min = 48.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = answer == uiState.answer, onClick = null)
                            Text(stringResource(answer.label), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                Heading(R.string.developer_saved_title)
                Text(
                    stringResource(
                        if (uiState.isResumeSaved) R.string.developer_saved_yes else R.string.developer_saved_no,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
                PaperOutlinedButton(onClick = onResetSavedResume, enabled = uiState.isResumeSaved) {
                    Text(stringResource(R.string.developer_saved_reset))
                }

                Text(
                    stringResource(R.string.developer_restart_hint),
                    Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                PaperButton(onClick = { context.restartApp() }, Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.developer_restart))
                }
            }
        }
    }
}

@Composable
private fun Heading(title: Int) {
    Text(
        stringResource(title),
        Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
}

private val MockAnswer.label: Int
    get() = when (this) {
        MockAnswer.Real -> R.string.developer_answer_real
        MockAnswer.Slow -> R.string.developer_answer_slow
        MockAnswer.NoNetwork -> R.string.developer_answer_no_network
        MockAnswer.ServerError -> R.string.developer_answer_server_error
        MockAnswer.Empty -> R.string.developer_answer_empty
    }

/** A new process, so that the resume is loaded from the start. */
private fun Context.restartApp() {
    val launch = checkNotNull(packageManager.getLaunchIntentForPackage(packageName))
    startActivity(Intent.makeRestartActivityTask(launch.component))
    Runtime.getRuntime().exit(0)
}
