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

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEvent
import net.opatry.resume.designsystem.theme.Motion

private data object RoleKey : NavMetadataKey<SheetRole>

private data object OrderKey : NavMetadataKey<Int>

private data object PagedKey : NavMetadataKey<Boolean>

/** Metadata of an entry that is a peer of others, such as a tab. [order] is its place among them, from the left. */
fun sectionSheet(order: Int): Map<String, Any> = metadata {
    put(RoleKey, SheetRole.Section)
    put(OrderKey, order)
}

/** Metadata of an entry opened from a section. */
fun detailSheet(): Map<String, Any> = metadata { put(RoleKey, SheetRole.Detail) }

/** Metadata of a detail with siblings to swipe to. Its content is a [PaperPager], which draws one sheet per page. */
fun pagedDetailSheet(): Map<String, Any> = metadata {
    put(RoleKey, SheetRole.Detail)
    put(PagedKey, true)
}

/** The rest of the pile: two blank sheets whose edges show around the section. Only drawn, never composed screens. */
private val PileEdges = listOf(
    SheetPose(x = -0.006f, rotation = -1.2f, height = 1.5.dp),
    SheetPose(x = 0.009f, rotation = 1.44f, height = 1.5.dp),
)

/** The blank edges of the pile, for a screen that is not in a [PaperNavDisplay] yet and must not jump when it is. */
@Composable
fun PaperPile(sheetPadding: PaddingValues, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        PileEdges.forEach { BlankSheet(Modifier.fillMaxSize().padding(sheetPadding), pose = it) }
    }
}

/** How much another sheet covers the current one, from 0 to 1. Read it while drawing or placing. */
val LocalSheetCover = compositionLocalOf<() -> Float> { { 0f } }

/**
 * How present each section is on screen, from 0 to 1, by its order. It lets a [PaperBar] follow a transition or a back
 * gesture: hand the same instance to both.
 */
@Stable
class SectionPresence {
    private val presences = mutableStateMapOf<Int, () -> Float>()

    fun isOnScreen(order: Int): Boolean = order in presences

    /** Between two sections while one replaces the other, or [default] when no section is on screen. */
    fun position(default: Int): Float =
        weightedPosition(presences.map { (order, presence) -> order to presence() }, default)

    @Composable
    internal fun Track(order: Int, presence: () -> Float) {
        DisposableEffect(order, presence) {
            presences[order] = presence
            onDispose { presences.remove(order, presence) }
        }
    }
}

internal fun weightedPosition(presences: List<Pair<Int, Float>>, default: Int): Float {
    val total = presences.sumOf { (_, presence) -> presence.toDouble() }.toFloat()
    // Too little of a section on screen to tell where it is going.
    if (total < 0.01f) return default.toFloat()
    return presences.sumOf { (order, presence) -> (order * presence).toDouble() }.toFloat() / total
}

/** What the last change of screen was: it tells each sheet which part it plays in the transition. */
private data class Travel(
    val isPop: Boolean = false,
    val isGesture: Boolean = false,
    val side: Int = 1,
)

/**
 * A [NavDisplay] where every entry is a sheet of paper. Entries only state what they are, with [sectionSheet] or
 * [detailSheet] or [pagedDetailSheet]; the movements, the folded corner and predictive back follow from that.
 *
 * @param pile drawn over the blank edges and under every screen, for what sticks out of a covered section
 */
@Composable
fun <T : Any> PaperNavDisplay(
    backStack: List<T>,
    onBack: () -> Unit,
    sectionPadding: PaddingValues,
    detailPadding: PaddingValues,
    dismissLabel: String,
    modifier: Modifier = Modifier,
    presence: SectionPresence = remember { SectionPresence() },
    pile: @Composable BoxScope.() -> Unit = {},
    entryProvider: (T) -> NavEntry<T>,
) {
    var travel by remember { mutableStateOf(Travel()) }

    fun move(next: Travel): ContentTransform {
        travel = next
        // Paper never fades: each sheet animates itself, and that animation keeps the leaving one composed.
        return EnterTransition.None togetherWith ExitTransition.None
    }

    val sheetDecorator = NavEntryDecorator<T> { entry ->
        val role = entry.metadata[RoleKey] ?: SheetRole.Section
        val transition = LocalNavAnimatedContentScope.current.transition
        // Linear, because a back gesture seeks it: the easing belongs to the poses.
        val away = transition.animateFloat(
            transitionSpec = { tween(Motion.SHEET_MS, easing = LinearEasing) },
            label = "sheet_away",
        ) { state -> if (state == EnterExitState.Visible) 0f else 1f }
        val isLeaving = transition.targetState == EnterExitState.PostExit

        // Only the sheet on top travels: the new one on the way in, the old one on the way back.
        fun isOnTop() = isLeaving == travel.isPop

        val cover = { if (isOnTop()) 0f else away.value }

        entry.metadata[OrderKey]?.let { order ->
            presence.Track(
                order,
                remember(away, transition) {
                    {
                        if (transition.targetState == EnterExitState.PostExit) {
                            1f - SheetMotion.slip(away.value, travel.isGesture)
                        } else {
                            SheetMotion.slip(1f - away.value, travel.isGesture)
                        }
                    }
                },
            )
        }
        if (role == SheetRole.Detail) {
            BlankSheet(Modifier.fillMaxSize().padding(sectionPadding), isVisible = { away.value == 0f })
        }
        val pose = {
            val progress = away.value
            when {
                !isOnTop() -> SheetMotion.nudge(progress, travel.side)
                !isLeaving -> SheetMotion.arrive(role, 1f - progress, travel.side)
                travel.isGesture -> SheetMotion.leave(role, progress, travel.side)
                else -> SheetMotion.leave(role, SheetMotion.ease(role, progress), travel.side)
            }
        }
        if (entry.metadata[PagedKey] == true) {
            val peek = transition.animateFloat(
                transitionSpec = {
                    if (targetState == EnterExitState.Visible) {
                        // The page that was asked for lands first, alone.
                        tween(Motion.PEEK_MS, delayMillis = Motion.SHEET_MS * 4 / 5, easing = LinearEasing)
                    } else {
                        // On the way back they are gone before the page falls for good.
                        tween(Motion.SHEET_MS / 3, easing = LinearEasing)
                    }
                },
                label = "sheet_peek",
            ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
            val hasLanded = transition.currentState == EnterExitState.Visible
            CompositionLocalProvider(
                LocalSheetCover provides cover,
                LocalPagedSheet provides PagedSheet(
                    padding = detailPadding,
                    dismissLabel = dismissLabel,
                    onDismiss = onBack,
                    pose = pose,
                    peek = { peek.value },
                    hasLanded = hasLanded,
                ),
            ) {
                entry.Content()
            }
        } else {
            PaperSheet(
                role = role,
                dismissLabel = dismissLabel,
                onDismiss = onBack,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (role == SheetRole.Section) sectionPadding else detailPadding),
                pose = pose,
                cover = cover,
            ) {
                CompositionLocalProvider(LocalSheetCover provides cover) {
                    Box(Modifier.fillMaxSize()) { entry.Content() }
                }
            }
        }
    }

    Box(modifier) {
        PaperPile(sectionPadding)
        Box(Modifier.fillMaxSize().padding(sectionPadding), content = pile)
        NavDisplay(
            backStack = backStack,
            onBack = onBack,
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), sheetDecorator),
            transitionSpec = {
                move(Travel(side = if (targetState.sectionOrder() >= initialState.sectionOrder()) 1 else -1))
            },
            popTransitionSpec = { move(Travel(isPop = true)) },
            predictivePopTransitionSpec = { edge ->
                move(Travel(isPop = true, isGesture = true, side = if (edge == NavigationEvent.EDGE_RIGHT) -1 else 1))
            },
            entryProvider = entryProvider,
        )
    }
}

/** The place of the section shown by this scene, or of the one below it for a detail. */
private fun <T : Any> Scene<T>.sectionOrder(): Int =
    (previousEntries + entries).mapNotNull { it.metadata[OrderKey] }.lastOrNull() ?: 0
