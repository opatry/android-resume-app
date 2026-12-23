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

import net.opatry.resume.model.Resume
import net.opatry.resume.model.ResumeFailure

/** The whole resume screen at any moment. Section and detail navigation is kept apart, in the back stack. */
sealed interface ResumeUiState {
    data object Idle : ResumeUiState

    data object Loading : ResumeUiState

    /**
     * The resume on screen. [staleFailure] is set when a refresh failed after it was shown: it is not up to date,
     * and says why.
     */
    data class Ready(val resume: Resume, val staleFailure: ResumeFailure? = null) : ResumeUiState {
        val isStale: Boolean get() = staleFailure != null
    }

    data object Empty : ResumeUiState

    /** The last load failed. While [isRetrying], a new one runs and the failure stays on screen. */
    data class Error(val failure: ResumeFailure, val isRetrying: Boolean = false) : ResumeUiState
}
