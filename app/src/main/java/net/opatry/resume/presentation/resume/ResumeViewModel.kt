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

package net.opatry.resume.presentation.resume

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.opatry.resume.data.ResumeRepository
import net.opatry.resume.model.ResumeLoad

class ResumeViewModel(
    private val repository: ResumeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ResumeUiState>(ResumeUiState.Idle)
    val uiState: StateFlow<ResumeUiState> = _uiState.asStateFlow()

    /** Loads the resume when nothing is loaded yet or the last attempt failed. Calls in any other state do nothing. */
    fun loadResume() {
        val pending = when (val current = _uiState.value) {
            ResumeUiState.Idle -> ResumeUiState.Loading
            is ResumeUiState.Error -> if (current.isRetrying) return else current.copy(isRetrying = true)
            ResumeUiState.Loading, ResumeUiState.Empty, is ResumeUiState.Ready -> return
        }

        _uiState.update { pending }
        viewModelScope.launch {
            val next = when (val load = repository.loadResume()) {
                is ResumeLoad.Loaded -> if (load.resume.isEmpty) {
                    ResumeUiState.Empty
                } else {
                    ResumeUiState.Ready(load.resume)
                }

                is ResumeLoad.Failed -> ResumeUiState.Error(load.failure)
            }
            _uiState.update { next }
        }
    }
}
