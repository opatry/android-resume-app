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

package net.opatry.resume.designsystem.paper

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * What a sheet is to the reader. The role alone decides how a sheet moves and whether its corner is folded,
 * so that the same movement always means the same thing. Choose the role, never a movement.
 */
enum class SheetRole {
    /** One of several peers, such as a tab. Slides sideways: it is put aside, not closed. */
    Section,

    /** Goes deeper into a section and stays a step of the back stack. Tossed on from below, falls off on back. */
    Detail,

    /** A short task over the current screen, not a step of the back stack. Thrown up from the bottom edge. */
    Modal,

    /** A question the reader must answer before going on. Comes down from the top edge, answered by its buttons. */
    Dialog,
    ;

    /** A folded corner means the sheet lies over the one being read, and can be dismissed. */
    val isDismissible: Boolean
        get() = when (this) {
            Section, Dialog -> false
            Detail, Modal -> true
        }
}

/**
 * Where a sheet is, relative to its place at rest.
 *
 * @property x shift to the right, as a fraction of the sheet width
 * @property y shift downwards, as a fraction of the sheet height
 * @property rotation in degrees, clockwise, around the centre
 * @property swing in degrees, clockwise, around the middle of the bottom edge: a page held there, whose top moves most
 * @property height above what lies below, which sets the length of the shadow
 */
data class SheetPose(
    val x: Float = 0f,
    val y: Float = 0f,
    val rotation: Float = 0f,
    val height: Dp = RestHeight,
    val swing: Float = 0f,
) {
    /** Both movements at once, such as a page that falls while it is still being turned. */
    operator fun plus(other: SheetPose) = SheetPose(
        x = x + other.x,
        y = y + other.y,
        rotation = rotation + other.rotation,
        height = maxOf(height, other.height),
        swing = swing + other.swing,
    )

    companion object {
        val RestHeight = 2.5.dp
        val Rest = SheetPose()
    }
}

/**
 * The movements of the paper language. Each one is a pure function of a progress from 0 to 1, so a back gesture can
 * seek it. `side` is 1 for the right and -1 for the left.
 */
object SheetMotion {
    private val ModalRest = SheetPose(rotation = -0.84f, height = 4.5.dp)

    /** Leans the other way than a modal sheet, which it may lie on. */
    private val DialogRest = SheetPose(rotation = 0.9f, height = 6.dp)

    /** How far a page leans while it is turned, and how far a page at rest leans back towards the one being read. */
    private const val TURN_SWING = 1.3f
    private const val PEEK_LEAN = 0.3f

    /** How far past its neighbour's place a page must be for nothing of it to show, as a fraction of its width. */
    private const val OUT_OF_SIGHT = 1.06f

    /** The furthest a page without a neighbour follows the finger, as a fraction of its width. */
    private const val MAX_PULL = 0.2f

    /** From rest (0) to gone (1). */
    fun leave(role: SheetRole, progress: Float, side: Int): SheetPose = when (role) {
        SheetRole.Section -> SheetPose(
            x = side * 1.2f * progress,
            rotation = side * 3.6f * progress,
            height = lerp(SheetPose.RestHeight, 10.dp, (progress * 3).coerceAtMost(1f)),
        )

        // The fall starts slowly and speeds up, like gravity: a short back gesture only loosens the sheet.
        SheetRole.Detail -> SheetPose(
            x = side * (0.15f * progress + 0.5f * progress.pow(2)),
            y = 1.3f * progress.pow(2.5f),
            rotation = side * (3f * progress + 15f * progress.pow(2)),
            height = lerp(SheetPose.RestHeight, 17.dp, (progress * 2).coerceAtMost(1f)),
        )

        SheetRole.Modal -> SheetPose(
            rotation = lerp(ModalRest.rotation, 5.4f, progress),
            height = lerp(ModalRest.height, 15.dp, progress),
        )

        // Its way from the top edge depends on the window: PaperDialog adds it.
        SheetRole.Dialog -> SheetPose(
            rotation = lerp(DialogRest.rotation, -4f, progress),
            height = lerp(DialogRest.height, 16.dp, progress),
        )
    }

    /** From out of sight (0) to rest (1). */
    fun arrive(role: SheetRole, progress: Float, side: Int): SheetPose = when (role) {
        SheetRole.Section -> leave(role, progress = 1f - easeOut(progress), side = side)

        SheetRole.Detail -> settle(progress).let { landed ->
            SheetPose(
                x = lerp(0.33f, 0f, landed),
                y = lerp(1.1f, 0f, landed),
                rotation = lerp(9f, 0f, landed),
                height = lerp(18.dp, SheetPose.RestHeight, landed.coerceAtMost(1f)),
            )
        }

        SheetRole.Modal, SheetRole.Dialog -> leave(role, progress = 1f - progress, side = side)
    }

    /** The sheet below is nudged by the one that moves over it, and is level again once it is still. */
    fun nudge(progress: Float, side: Int): SheetPose =
        SheetPose(rotation = side * 0.84f * sin(PI.toFloat() * progress))

    /**
     * A page among its siblings, from the place of the one on the left (-1) to the one on the right (1). The finger
     * moves it sideways; this is what it does besides. It lifts off and leans outwards on the way, so that the desk
     * opens between two pages, and lies flat once it is the one being read (0).
     */
    fun turn(distance: Float): SheetPose {
        val away = distance.coerceIn(-1f, 1f)
        // Squared, so that it starts gently: a page that has barely moved has barely left the desk.
        val flight = sin(PI.toFloat() * abs(away)).pow(2)
        return SheetPose(
            y = -0.012f * flight,
            height = lerp(SheetPose.RestHeight, 12.dp, flight),
            swing = away.sign * TURN_SWING * flight - away * PEEK_LEAN,
        )
    }

    /** The siblings slip in from the sides, from out of sight (0) to where only their edge shows (1). */
    fun peek(progress: Float, distance: Float): SheetPose {
        val hidden = OUT_OF_SIGHT - abs(distance).coerceAtMost(1f)
        return SheetPose(x = distance.sign * hidden * (1f - easeOut(progress)))
    }

    /** There is no page further on: this one holds back more and more. [pull] is a fraction of its width. */
    fun resist(pull: Float): SheetPose {
        val x = pull.sign * MAX_PULL * (1f - 1f / (1f + 2f * abs(pull)))
        return SheetPose(x = x, swing = 6.5f * x)
    }

    /** How much of a finger's [delta] goes into letting go of [pull], before the pages can move again. */
    fun release(pull: Float, delta: Float): Float =
        if (pull * delta < 0f) delta.sign * minOf(abs(delta), abs(pull)) else 0f

    /** Without a finger on the screen, a section starts and stops gently. A detail keeps its own acceleration. */
    fun ease(role: SheetRole, progress: Float): Float = when (role) {
        SheetRole.Section -> FastOutSlowInEasing.transform(progress)
        SheetRole.Detail, SheetRole.Modal, SheetRole.Dialog -> progress
    }

    /**
     * The slip of the bottom bar, next to the sheets it follows. It lands before the sheet does, but trails behind a
     * finger: the bar is further away than the sheet.
     */
    fun slip(progress: Float, isGesture: Boolean): Float =
        if (isGesture) progress.pow(1.6f) else easeOut((progress / 0.75f).coerceAtMost(1f))

    private fun easeOut(progress: Float) = 1f - (1f - progress).pow(3)

    /** Goes slightly past the resting place, then comes back to it. */
    private fun settle(progress: Float) = 1f + 1.6f * (progress - 1f).pow(3) + 0.6f * (progress - 1f).pow(2)
}
