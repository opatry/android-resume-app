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

package net.opatry.resume.ui.links

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.ui.graphics.toArgb
import androidx.core.net.toUri
import net.opatry.resume.designsystem.theme.Desk
import net.opatry.resume.diagnostics.Analytics
import net.opatry.resume.diagnostics.AnalyticsEvent
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.presentation.links.LinkRoute
import net.opatry.resume.presentation.links.linkRouteFor

/**
 * Opens links where they belong: an email goes to a mail app, a web link to the app that owns it when there is one
 * besides the browsers, and otherwise to a browser tab over this app, in the colour of the desk. [context] must be an
 * activity. Each link opened is measured, with what it leads to.
 */
class LinkUriHandler(
    private val context: Context,
    private val logger: AppLogger,
    private val analytics: Analytics,
) {

    fun open(link: ExternalLink) {
        analytics.track(AnalyticsEvent.LinkOpen(link.kind, link.network))
        openUri(link.url)
    }

    private fun openUri(uri: String) {
        val target = uri.toUri()
        if (target.scheme == "mailto") {
            openMail(target)
            return
        }
        val view = Intent(Intent.ACTION_VIEW, target).addCategory(Intent.CATEGORY_BROWSABLE)
        val resolved = context.packageManager.queryIntentActivities(view, PackageManager.MATCH_DEFAULT_ONLY)
        when (val route = linkRouteFor(resolved.map { it.activityInfo.packageName }, browsers(), context.packageName)) {
            LinkRoute.CustomTab -> openCustomTab(uri)
            is LinkRoute.NativeApp -> openNativeApp(uri, view, route.packages, resolved)
        }
    }

    private fun openMail(address: Uri) {
        try {
            context.startActivity(Intent(Intent.ACTION_SENDTO, address))
        } catch (e: ActivityNotFoundException) {
            logger.nonFatal(e, where = "link.mail")
        }
    }

    private fun openNativeApp(uri: String, view: Intent, packages: List<String>, resolved: List<ResolveInfo>) {
        val launch = if (packages.size == 1) {
            view.setPackage(packages.single())
        } else {
            // Several apps own the link: the chooser offers them, and not the browsers that also answer.
            val excluded = resolved
                .filter { it.activityInfo.packageName !in packages }
                .map { ComponentName(it.activityInfo.packageName, it.activityInfo.name) }
            Intent.createChooser(view, null).putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, excluded.toTypedArray())
        }
        try {
            context.startActivity(launch)
        } catch (e: ActivityNotFoundException) {
            logger.nonFatal(e, where = "link.open.app")
            openCustomTab(uri)
        }
    }

    private fun browsers(): Set<String> {
        val probe = Intent(Intent.ACTION_VIEW, "https://www.example.com".toUri()).addCategory(Intent.CATEGORY_BROWSABLE)
        val installed = context.packageManager
            .queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY)
            .map { it.activityInfo.packageName }
        return (installed + listOfNotNull(CustomTabsClient.getPackageName(context, null))).toSet()
    }

    private fun openCustomTab(uri: String) {
        val colors = CustomTabColorSchemeParams.Builder().setToolbarColor(Desk.toArgb()).build()
        val tab = CustomTabsIntent.Builder()
            .setColorScheme(CustomTabsIntent.COLOR_SCHEME_LIGHT)
            .setDefaultColorSchemeParams(colors)
            .setShowTitle(true)
            .build()
        try {
            tab.launchUrl(context, uri.toUri())
        } catch (e: ActivityNotFoundException) {
            logger.nonFatal(e, where = "link.open")
        }
    }
}
