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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SheetMotionTest {

    @Test
    fun `given a section or a detail, when it has arrived, then it should lie level in its place`() {
        listOf(SheetRole.Section, SheetRole.Detail).forEach { role ->
            // When
            val pose = SheetMotion.arrive(role, progress = 1f, side = 1)

            // Then
            assertAtRest(pose)
        }
    }

    @Test
    fun `given a section or a detail, when a back gesture has not moved yet, then it should not jump`() {
        listOf(SheetRole.Section, SheetRole.Detail).forEach { role ->
            // When
            val pose = SheetMotion.leave(role, progress = 0f, side = 1)

            // Then
            assertAtRest(pose)
        }
    }

    @Test
    fun `given a section, when it leaves, then it should go out sideways, towards the swipe`() {
        // When
        val toTheRight = SheetMotion.leave(SheetRole.Section, progress = 1f, side = 1)
        val toTheLeft = SheetMotion.leave(SheetRole.Section, progress = 1f, side = -1)

        // Then
        assertTrue(toTheRight.x > 1f)
        assertTrue(toTheLeft.x < -1f)
        assertEquals(0f, toTheRight.y, 0f)
    }

    @Test
    fun `given a detail, when it lands, then it should go just past its place`() {
        // When
        val highest = (0..100).minOf { SheetMotion.arrive(SheetRole.Detail, progress = it / 100f, side = 1).y }

        // Then
        assertTrue("$highest", highest < -0.005f && highest > -0.02f)
    }

    @Test
    fun `given a detail, when it leaves, then it should fall out through the bottom`() {
        // When
        val pose = SheetMotion.leave(SheetRole.Detail, progress = 1f, side = 1)

        // Then
        assertTrue(pose.y > 1f)
    }

    @Test
    fun `given a detail, when a back gesture is short, then it should barely drop`() {
        // When
        val pose = SheetMotion.leave(SheetRole.Detail, progress = 0.2f, side = 1)

        // Then
        assertTrue(pose.y < 0.05f)
    }

    @Test
    fun `given a sheet below a moving one, when nothing moves any more, then it should be level`() {
        assertEquals(0f, SheetMotion.nudge(progress = 0f, side = 1).rotation, 0.001f)
        assertEquals(0f, SheetMotion.nudge(progress = 1f, side = 1).rotation, 0.001f)
    }

    @Test
    fun `given sibling pages, when one is being read, then it should lie level and the others lean towards it`() {
        assertAtRest(SheetMotion.turn(distance = 0f))
        assertEquals(-0.3f, SheetMotion.turn(distance = 1f).swing, 0.001f)
        assertEquals(0.3f, SheetMotion.turn(distance = -1f).swing, 0.001f)
    }

    @Test
    fun `given two pages, when halfway from one to the other, then both should be lifted and lean apart`() {
        // When
        val left = SheetMotion.turn(distance = -0.5f)
        val right = SheetMotion.turn(distance = 0.5f)

        // Then
        assertTrue(left.swing < -1f && right.swing > 1f)
        assertTrue(left.y < 0f && right.y < 0f)
        assertTrue(left.height > SheetPose.RestHeight && right.height > SheetPose.RestHeight)
    }

    @Test
    fun `given a page being read, when a swipe has only started, then it should barely lean`() {
        assertTrue(SheetMotion.turn(distance = -0.1f).swing in -0.2f..0f)
        assertTrue(SheetMotion.turn(distance = 0.1f).swing in 0f..0.2f)
    }

    @Test
    fun `given siblings that have not slipped in yet, when a page lands, then they should be out of sight`() {
        assertEquals(0.06f, SheetMotion.peek(progress = 0f, distance = 1f).x, 0.001f)
        assertEquals(-0.06f, SheetMotion.peek(progress = 0f, distance = -1f).x, 0.001f)
        // Going back in the middle of a swipe: it has further to go.
        assertEquals(0.66f, SheetMotion.peek(progress = 0f, distance = 0.4f).x, 0.001f)
        assertEquals(0f, SheetMotion.peek(progress = 1f, distance = 1f).x, 0.001f)
    }

    @Test
    fun `given the last page, when it is pulled further, then it should follow less and less, and never far`() {
        // When
        val short = SheetMotion.resist(pull = -0.1f)
        val long = SheetMotion.resist(pull = -1f)

        // Then
        assertTrue("${short.x}", short.x < 0f && short.x > -0.1f)
        assertTrue("${long.x}", long.x < short.x && long.x > -0.2f)
        assertAtRest(SheetMotion.resist(pull = 0f))
    }

    @Test
    fun `given a page pulled past the end, when the finger comes back, then the pull should be let go first`() {
        assertEquals(-30f, SheetMotion.release(pull = 100f, delta = -30f), 0f)
        assertEquals(-100f, SheetMotion.release(pull = 100f, delta = -130f), 0f)
        assertEquals(0f, SheetMotion.release(pull = 100f, delta = 30f), 0f)
    }

    @Test
    fun `given the roles, when asking for a folded corner, then only what lies over the reading sheet has one`() {
        assertEquals(
            listOf(SheetRole.Detail, SheetRole.Modal),
            SheetRole.entries.filter(SheetRole::isDismissible),
        )
    }

    @Test
    fun `given a tab is tapped, when the sheet is nearly there, then the slip should have landed`() {
        assertEquals(0f, SheetMotion.slip(progress = 0f, isGesture = false), 0.001f)
        assertEquals(1f, SheetMotion.slip(progress = 0.8f, isGesture = false), 0.001f)
    }

    @Test
    fun `given a back gesture, when it is halfway, then the slip should trail behind and still land with the sheet`() {
        assertTrue(SheetMotion.slip(progress = 0.5f, isGesture = true) < 0.4f)
        assertEquals(1f, SheetMotion.slip(progress = 1f, isGesture = true), 0.001f)
    }

    private fun assertAtRest(pose: SheetPose) {
        assertEquals(0f, pose.x, 0.001f)
        assertEquals(0f, pose.y, 0.001f)
        assertEquals(0f, pose.rotation, 0.001f)
        assertEquals(0f, pose.swing, 0.001f)
        assertEquals(2.5f, pose.height.value, 0.001f)
    }

    @Test
    fun `given a dialog, when it has landed, then it should lie askew, the other way than a modal sheet`() {
        // When
        val dialog = SheetMotion.arrive(SheetRole.Dialog, progress = 1f, side = 1)
        val modal = SheetMotion.arrive(SheetRole.Modal, progress = 1f, side = 1)

        // Then
        assertTrue("${dialog.rotation}", dialog.rotation in 0.5f..1.5f)
        assertTrue("${modal.rotation}", modal.rotation < 0f)
    }

    @Test
    fun `given a dialog, when it comes down, then it should turn and its shadow shrink all the way`() {
        // When
        val poses = (0..10).map { SheetMotion.arrive(SheetRole.Dialog, progress = it / 10f, side = 1) }

        // Then
        assertTrue(poses.zipWithNext().all { (before, after) -> after.rotation > before.rotation })
        assertTrue(poses.zipWithNext().all { (before, after) -> after.height < before.height })
    }
}
