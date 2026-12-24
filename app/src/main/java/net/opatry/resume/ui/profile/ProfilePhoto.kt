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

package net.opatry.resume.ui.profile

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import net.opatry.resume.designsystem.theme.Motion
import net.opatry.resume.designsystem.theme.PaperShadow

internal val PhotoGap = 16.dp

private val PhotoBorder = 6.dp
internal val PhotoSize = DpSize(76.dp + PhotoBorder * 2, 88.dp + PhotoBorder * 2)

/** A print with a white border, held to the top edge of the sheet by a paperclip. */
@Composable
internal fun PhotoPrint(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .rotate(-2f)
            .drawBehind { drawRect(PaperShadow, topLeft = Offset(1.5.dp.toPx(), 2.5.dp.toPx())) }
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
            .size(PhotoSize)
            .padding(PhotoBorder),
        content = content,
    )
}

/** A double tap draws glasses and a moustache on the photo, a tap fades them out. */
@Composable
internal fun ProfilePhoto(pictureUrl: String, modifier: Modifier = Modifier) {
    var isDoodled by rememberSaveable { mutableStateOf(false) }
    val drawn = remember { Animatable(if (isDoodled) 1f else 0f) }
    val ink = remember { Animatable(1f) }
    LaunchedEffect(isDoodled) {
        if (isDoodled) {
            // Asked again while the previous one fades out: start from a clean photo.
            if (ink.value < 1f) drawn.snapTo(0f)
            ink.snapTo(1f)
            drawn.animateTo(1f, tween(Motion.DOODLE_MS, easing = LinearEasing))
        } else {
            ink.animateTo(0f, tween(Motion.STATE_FADE_MS))
            drawn.snapTo(0f)
        }
    }

    PhotoPrint(
        modifier.pointerInput(isDoodled) {
            // Waiting for a double tap delays a tap: only one of them is listened to at a time.
            if (isDoodled) {
                detectTapGestures(onTap = { isDoodled = false })
            } else {
                detectTapGestures(onDoubleTap = { isDoodled = true })
            }
        },
    ) {
        PhotoPlaceholder(Modifier.fillMaxSize())
        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current)
                .data(pictureUrl)
                // Coil does not follow the animation setting of the device.
                .crossfade(if (ValueAnimator.areAnimatorsEnabled()) Motion.PHOTO_FADE_MS else 0)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        PhotoDoodle(Modifier.fillMaxSize().graphicsLayer { alpha = ink.value }) { drawn.value }
    }
}
