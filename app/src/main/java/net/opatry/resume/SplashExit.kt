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

package net.opatry.resume

import android.animation.ValueAnimator
import androidx.core.splashscreen.SplashScreen
import net.opatry.resume.designsystem.theme.Motion

/** Lets the tie land before the app shows: by default the splash is cut as soon as the first frame is ready. */
fun SplashScreen.exitOnceTieLanded() {
    setOnExitAnimationListener { splash ->
        val remainingMillis = remainingSplashMillis(
            startMillis = splash.iconAnimationStartMillis,
            durationMillis = splash.iconAnimationDurationMillis,
            nowMillis = System.currentTimeMillis(),
            animationsEnabled = ValueAnimator.areAnimatorsEnabled(),
        )
        splash.view.animate()
            .alpha(0f)
            .setStartDelay(remainingMillis)
            .setDuration(Motion.SPLASH_EXIT_MS.toLong())
            .withEndAction(splash::remove)
            .start()
    }
}

/** Both the start and the duration are 0 when the system shows no animated icon. */
internal fun remainingSplashMillis(
    startMillis: Long,
    durationMillis: Long,
    nowMillis: Long,
    animationsEnabled: Boolean,
): Long {
    if (!animationsEnabled || startMillis <= 0) return 0
    return (startMillis + durationMillis - nowMillis).coerceIn(0, durationMillis.coerceAtLeast(0))
}
