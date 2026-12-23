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

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

        company.contains("bnp", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_bnp_paribas), null, modifier)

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

        name.contains("taskfolio", ignoreCase = true) -> AppIcon(R.drawable.logo_taskfolio, modifier)

        name.contains("mes comptes", ignoreCase = true) -> AppIcon(R.drawable.logo_mes_comptes, modifier)

        name.contains("hello bank", ignoreCase = true) -> AppIcon(R.drawable.logo_hello_bank, modifier)

        name.contains("h₂go", ignoreCase = true) -> AppIcon(R.drawable.logo_h2go, modifier)

        else -> fallback()
    }
}

/** A square app icon, its corners rounded in proportion to its size. */
@Composable
private fun AppIcon(@DrawableRes icon: Int, modifier: Modifier) {
    Image(painterResource(icon), null, modifier.clip(RoundedCornerShape(percent = 22)))
}

/** Icon of a social network, matched on its name. */
fun socialNetworkIcon(network: String): ImageVector? = when {
    network.equals("twitter", ignoreCase = true) -> LucideIcons.Twitter
    network.equals("github", ignoreCase = true) -> LucideIcons.Github
    network.equals("linkedin", ignoreCase = true) -> LucideIcons.Linkedin
    network.equals("mastodon", ignoreCase = true) -> LucideIcons.Mastodon
    else -> null
}
