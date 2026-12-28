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

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import net.opatry.resume.designsystem.theme.Desk
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.diagnostics.Analytics
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.ui.links.LinkUriHandler
import net.opatry.resume.ui.links.LocalLinkOpener
import net.opatry.resume.ui.resume.ResumeScreen
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val appLogger: AppLogger by inject()
    private val analytics: Analytics by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().exitOnceTieLanded()
        super.onCreate(savedInstanceState)

        appLogger.event("app_started")

        // The theme is light only, so the bar icons stay dark even when the system is in dark mode.
        val barStyle = SystemBarStyle.light(scrim = Color.TRANSPARENT, darkScrim = Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)

        val linkOpener = LinkUriHandler(context = this, logger = appLogger, analytics = analytics)
        setContent {
            MyResumeTheme {
                CompositionLocalProvider(LocalLinkOpener provides linkOpener::open) {
                    Surface(color = Desk) {
                        ResumeScreen()
                    }
                }
            }
        }
    }
}
