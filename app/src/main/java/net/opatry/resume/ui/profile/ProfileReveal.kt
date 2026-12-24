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

package net.opatry.resume.ui.profile

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import net.opatry.resume.designsystem.theme.Motion
import kotlin.math.PI
import kotlin.math.sin

/** What the profile is made of, in the order it appears. */
internal enum class ProfileItem { Picture, Name, JobTitle, Description, Button, Interests }

/** The movements of the blank resume and of its replacement, as functions of a progress from 0 to 1. */
internal object ProfileRevealMotion {
    /** How visible the real [item] is. Each one starts a little after the previous one. */
    fun item(progress: Float, item: ProfileItem): Float {
        val start = 0.5f * item.ordinal / ProfileItem.entries.lastIndex
        return EaseInOutCubic.transform(part(progress, start, start + 0.5f))
    }

    /** How far the blank strip at [index] has landed. */
    fun landing(progress: Float, index: Int): Float =
        EaseOutCubic.transform(part(progress, index * 0.036f, index * 0.036f + 0.34f))

    /** How lifted the blank strip at [index] is, while a wave goes down the sheet. It starts and ends at rest. */
    fun wave(progress: Float, index: Int): Float {
        val lift = sin(PI.toFloat() * part(progress, index * 0.032f, index * 0.032f + 0.25f))
        return lift * lift
    }

    private fun part(progress: Float, start: Float, end: Float) = ((progress - start) / (end - start)).coerceIn(0f, 1f)
}

/** Takes the screen from the blank resume to the real one. [isDone] at once when the resume was already there. */
@Stable
internal class ProfileReveal(isDone: Boolean) {
    private val landing = Animatable(0f)
    private val wave = Animatable(0f)
    private val reveal = Animatable(if (isDone) 1f else 0f)

    val isDone by derivedStateOf { reveal.value == 1f }

    /** Lays the blank strips, unless the load is so fast that they would only flash, then keeps them moving. */
    suspend fun showBlank() {
        landing.animateTo(1f, tween(LANDING_MS, delayMillis = PATIENCE_MS, easing = LinearEasing))
        wave.animateTo(1f, infiniteRepeatable(tween(WAVE_MS, easing = LinearEasing)))
    }

    /** The blank resume gave way to a message: it does not come back with the real one. */
    suspend fun hideBlank() {
        landing.animateTo(0f, tween(Motion.STATE_FADE_MS, easing = LinearEasing))
    }

    suspend fun showResume() {
        reveal.animateTo(1f, tween(Motion.REVEAL_MS, easing = LinearEasing))
    }

    fun overall(): Float = EaseInOutCubic.transform(reveal.value)

    fun item(item: ProfileItem): Float = ProfileRevealMotion.item(reveal.value, item)

    /** The print is the same before and after, so it stays in place instead of fading into itself. */
    fun picture(): Float = maxOf(ProfileRevealMotion.landing(landing.value, index = 0), item(ProfileItem.Picture))

    fun landing(index: Int): Float = ProfileRevealMotion.landing(landing.value, index)

    fun wave(index: Int): Float = ProfileRevealMotion.wave(wave.value, index)

    private companion object {
        const val PATIENCE_MS = 300
        const val LANDING_MS = 900
        const val WAVE_MS = 2800
    }
}
