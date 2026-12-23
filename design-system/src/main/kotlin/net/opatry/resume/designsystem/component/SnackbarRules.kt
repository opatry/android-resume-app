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

package net.opatry.resume.designsystem.component

import androidx.compose.material3.SnackbarDuration

private const val ShortMillis = 4_000L
private const val LongMillis = 10_000L
private const val LargeFontScale = 1.3f
private const val LongActionLabel = 12

/** The choices of the snackbar that need no screen to be made. */
internal object SnackbarRules {
    /** How long a slip stays before the accessibility settings are asked, with the durations of Material. */
    fun millis(duration: SnackbarDuration): Long = when (duration) {
        SnackbarDuration.Short -> ShortMillis
        SnackbarDuration.Long -> LongMillis
        SnackbarDuration.Indefinite -> Long.MAX_VALUE
    }

    /** An action leaves too little room beside it for the message when the font or its label is large. */
    fun isActionOnNewLine(actionLabel: String?, fontScale: Float): Boolean =
        actionLabel != null && (fontScale > LargeFontScale || actionLabel.length > LongActionLabel)
}
