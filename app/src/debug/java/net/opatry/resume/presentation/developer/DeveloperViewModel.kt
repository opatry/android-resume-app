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

package net.opatry.resume.presentation.developer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.opatry.resume.data.MockAnswer
import net.opatry.resume.data.MockAnswerStore
import net.opatry.resume.data.ResumeCache

sealed interface DeveloperUiState {
    data object Loading : DeveloperUiState

    data class Ready(val answer: MockAnswer, val isResumeSaved: Boolean) : DeveloperUiState
}

class DeveloperViewModel(
    private val answers: MockAnswerStore,
    private val cache: ResumeCache,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DeveloperUiState>(DeveloperUiState.Loading)
    val uiState: StateFlow<DeveloperUiState> = _uiState.asStateFlow()

    fun loadTools() {
        viewModelScope.launch { publish() }
    }

    fun selectAnswer(answer: MockAnswer) {
        viewModelScope.launch {
            answers.write(answer)
            publish()
        }
    }

    fun resetSavedResume() {
        viewModelScope.launch {
            cache.clear()
            publish()
        }
    }

    private suspend fun publish() {
        val next = DeveloperUiState.Ready(answer = answers.read(), isResumeSaved = cache.isSaved())
        _uiState.update { next }
    }
}
