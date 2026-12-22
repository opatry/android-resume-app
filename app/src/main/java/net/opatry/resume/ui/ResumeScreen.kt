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

package net.opatry.resume.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.model.Profile
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.presentation.resume.ResumeUiState
import net.opatry.resume.presentation.resume.ResumeViewModel
import org.koin.androidx.compose.koinViewModel

/** Entry point: owns the ViewModel and asks it to load. */
@Composable
fun ResumeScreen(viewModel: ResumeViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadResume()
    }

    ResumeContent(uiState = uiState, onRetry = viewModel::loadResume)
}

@Composable
fun ResumeContent(uiState: ResumeUiState, onRetry: () -> Unit) {
    when (uiState) {
        is ResumeUiState.Ready -> ResumeNavigation(uiState.resume)

        ResumeUiState.Idle, ResumeUiState.Loading -> ResumeFrame(profile = null) { innerPadding ->
            Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        ResumeUiState.Empty -> ResumeFrame(profile = null) { innerPadding ->
            StatusMessage(
                message = stringResource(R.string.resume_empty),
                modifier = Modifier.padding(innerPadding),
            )
        }

        is ResumeUiState.Error -> ResumeFrame(profile = null) { innerPadding ->
            StatusMessage(
                message = failureMessage(uiState.failure),
                modifier = Modifier.padding(innerPadding),
                action = {
                    PaperButton(onClick = onRetry) {
                        Text(stringResource(R.string.retry))
                    }
                },
            )
        }
    }
}

/** The header shared by every state: the profile once it is loaded, the app name before. */
@Composable
fun ResumeFrame(profile: Profile?, content: @Composable (PaddingValues) -> Unit) {
    Scaffold(topBar = { ResumeTopBar(profile) }) { innerPadding ->
        content(innerPadding)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResumeTopBar(profile: Profile?) {
    LargeTopAppBar(
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(profile?.name ?: stringResource(R.string.app_name))
                profile?.label?.let { label ->
                    Text(label, style = MaterialTheme.typography.titleSmall)
                }
            }
        },
        navigationIcon = {
            profile?.pictureUrl?.let { picture ->
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    ProfilePicture(picture)
                }
            }
        },
    )
}

@Composable
private fun failureMessage(failure: ResumeFailure): String = when (failure) {
    ResumeFailure.Network -> stringResource(R.string.error_network)
    is ResumeFailure.Server -> stringResource(R.string.error_server, failure.statusCode)
    ResumeFailure.Unreadable -> stringResource(R.string.error_unreadable)
    ResumeFailure.Unexpected -> stringResource(R.string.error_unexpected)
}

@Composable
private fun StatusMessage(
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, textAlign = TextAlign.Center)
        action?.let {
            Spacer(Modifier.size(16.dp))
            it()
        }
    }
}

@Composable
private fun ProfilePicture(pictureUrl: String) {
    AsyncImage(
        pictureUrl, null,
        Modifier
            .clip(CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
    )
}
