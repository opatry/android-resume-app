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

package net.opatry.resume.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import net.opatry.resume.BuildConfig
import net.opatry.resume.R
import net.opatry.resume.designsystem.component.PaperInitial
import net.opatry.resume.designsystem.icon.LucideIcons

/** Logo of a company, matched on its name, or its initial on a slip of paper that depends on its [position]. */
@Composable
fun CompanyLogo(company: String, position: Int, size: Dp) {
    LogoOrInitial(if (BuildConfig.SHOW_THIRD_PARTY_LOGOS) thirdPartyCompanyLogo(company) else null, company, position, size)
}

/** Logo of a project, matched on its name, or its initial on a slip of paper that depends on its [position]. */
@Composable
fun ProjectLogo(name: String, position: Int, size: Dp) {
    val logo = ownAppLogo(name) ?: if (BuildConfig.SHOW_THIRD_PARTY_LOGOS) thirdPartyProjectLogo(name) else null
    LogoOrInitial(logo, name, position, size)
}

@Composable
private fun LogoOrInitial(logo: Logo?, name: String, position: Int, size: Dp) {
    if (logo == null) {
        PaperInitial(name, position, size)
    } else {
        val modifier = Modifier.size(size)
        Image(
            painterResource(logo.image),
            contentDescription = null,
            modifier = if (logo.isAppIcon) modifier.clip(AppIconShape) else modifier,
        )
    }
}

/** @property isAppIcon a square image, whose corners are to be rounded */
private class Logo(@param:DrawableRes val image: Int, val isAppIcon: Boolean = false)

/** In proportion to the size of the icon. */
private val AppIconShape = RoundedCornerShape(percent = 22)

private fun ownAppLogo(name: String): Logo? = when {
    name.contains("taskfolio", ignoreCase = true) -> Logo(R.drawable.logo_taskfolio, isAppIcon = true)
    name.contains("h₂go", ignoreCase = true) -> Logo(R.drawable.logo_h2go, isAppIcon = true)
    name.contains("nafix", ignoreCase = true) -> Logo(R.drawable.logo_nafix, isAppIcon = true)
    name.contains("shiki", ignoreCase = true) -> Logo(R.drawable.logo_shiki, isAppIcon = true)
    else -> null
}

private fun thirdPartyCompanyLogo(company: String): Logo? = when {
    company.contains("myscript", ignoreCase = true) -> Logo(R.drawable.logo_myscript)
    company.contains("microej", ignoreCase = true) -> Logo(R.drawable.microej)
    company.contains("bnp", ignoreCase = true) -> Logo(R.drawable.logo_bnp_paribas)
    else -> null
}

private fun thirdPartyProjectLogo(name: String): Logo? = when {
    name.contains("nebo", ignoreCase = true) -> Logo(R.drawable.logo_nebo)
    name.contains("calculator", ignoreCase = true) -> Logo(R.drawable.logo_calculator2)
    name.contains("delta dore", ignoreCase = true) -> Logo(R.drawable.logo_delta_dore)
    name.contains("microej", ignoreCase = true) -> Logo(R.drawable.microej)
    name.contains("dell", ignoreCase = true) -> Logo(R.drawable.logo_dell)
    name.contains("mes comptes", ignoreCase = true) -> Logo(R.drawable.logo_mes_comptes, isAppIcon = true)
    name.contains("hello bank", ignoreCase = true) -> Logo(R.drawable.logo_hello_bank, isAppIcon = true)
    else -> null
}

/** Icon of a social network, matched on its name. */
fun socialNetworkIcon(network: String): ImageVector? = when {
    network.equals("twitter", ignoreCase = true) -> LucideIcons.Twitter
    network.equals("github", ignoreCase = true) -> LucideIcons.Github
    network.equals("linkedin", ignoreCase = true) -> LucideIcons.Linkedin
    else -> null
}
