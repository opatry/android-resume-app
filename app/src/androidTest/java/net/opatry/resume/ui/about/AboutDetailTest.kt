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

package net.opatry.resume.ui.about

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import net.opatry.resume.designsystem.theme.MyResumeTheme
import org.junit.Rule
import org.junit.Test

class AboutDetailTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun givenTheAboutSheet_whenItsTitleIsTapped_thenTheVersionCodeShowsUntilTheNextTap() {
        // Given
        compose.setContent {
            MyResumeTheme {
                AboutDetail(email = "ada@example.com", onBack = {}, onOpenLink = {}, onCredits = {}, onDeveloper = null)
            }
        }
        val title = compose.onNodeWithText("About this app").assertHasClickAction()
        // Off CI, the version code is always 1.
        val versionCode = compose.onNodeWithText("(1)", substring = true)
        versionCode.assertDoesNotExist()

        // When
        title.performClick()

        // Then
        versionCode.assertExists()
        title.performClick()
        versionCode.assertDoesNotExist()
    }
}
