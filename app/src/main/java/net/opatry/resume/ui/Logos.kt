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

package net.opatry.resume.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import net.opatry.resume.R
import net.opatry.resume.designsystem.icon.LucideIcons

/** Logo of a company, matched on its name. Nothing is drawn for an unknown company. */
@Composable
fun CompanyLogo(company: String, modifier: Modifier = Modifier) {
    when {
        company.contains("myscript", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_myscript), null, modifier)

        company.contains("microej", ignoreCase = true) ->
            Image(painterResource(R.drawable.microej), null, modifier)

        else -> Spacer(modifier)
    }
}

/** Logo of a project, matched on its name. A project without a known logo gets a spacer, or nothing when [fallbackToSpacer] is false. */
@Composable
fun ProjectLogo(name: String?, modifier: Modifier = Modifier, fallbackToSpacer: Boolean = true) {
    val fallback: @Composable () -> Unit = {
        if (fallbackToSpacer) Spacer(modifier)
    }
    when {
        name == null -> fallback()
        name.contains("nebo", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_nebo), null, modifier)

        name.contains("calculator", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_calculator2), null, modifier)

        name.contains("delta dore", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_delta_dore), null, modifier)

        name.contains("microej", ignoreCase = true) ->
            Image(painterResource(R.drawable.microej), null, modifier)

        name.contains("dell", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_dell), null, modifier)

        name.contains("taskfolio", ignoreCase = true) ->
            Box(
                modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(Color(0xFF023232)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    LucideIcons.CircleCheck,
                    null,
                    Modifier.fillMaxSize(.7f),
                    tint = Color(0xFF81FFDE)
                )
            }

        else -> fallback()
    }
}

/** Icon of a social network, matched on its name. */
fun socialNetworkIcon(network: String): ImageVector? = when {
    network.equals("twitter", ignoreCase = true) -> LucideIcons.Twitter
    network.equals("github", ignoreCase = true) -> LucideIcons.Github
    network.equals("linkedin", ignoreCase = true) -> LucideIcons.Linkedin
    network.equals("mastodon", ignoreCase = true) -> LucideIcons.Mastodon
    else -> null
}
