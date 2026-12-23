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

package net.opatry.resume.designsystem.component

import androidx.compose.animation.core.EaseInOutCubic

/**
 * One turn of [PaperclipIndicator], as functions of a progress from 0 to 1: the full wire fades out, is drawn again,
 * then holds. It ends on the full wire because this is where Compose stops when the device has animations off.
 */
internal object PaperclipCycle {
    const val FADE_END = 0.14f
    private const val DRAW_END = 0.89f

    /** The part of the wire that is drawn. */
    fun drawn(cycle: Float): Float =
        if (cycle < FADE_END) 1f else EaseInOutCubic.transform(progress(cycle, FADE_END, DRAW_END))

    fun alpha(cycle: Float): Float = if (cycle < FADE_END) 1f - progress(cycle, 0f, FADE_END) else 1f

    private fun progress(value: Float, start: Float, end: Float) = ((value - start) / (end - start)).coerceIn(0f, 1f)
}
