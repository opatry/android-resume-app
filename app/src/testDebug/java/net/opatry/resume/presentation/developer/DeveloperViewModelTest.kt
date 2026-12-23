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

package net.opatry.resume.presentation.developer

import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import net.opatry.resume.data.MockAnswer
import net.opatry.resume.data.MockAnswerStore
import net.opatry.resume.data.ResumeCache
import net.opatry.resume.data.SavedResume
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DeveloperViewModelTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun store() = MockAnswerStore(File(folder.root, "mock"))

    private fun cache() = ResumeCache(File(folder.root, "resume.json"))

    private fun viewModel() = DeveloperViewModel(store(), cache())

    @Test
    fun `given nothing chosen nor saved, when the tools open, then the real answer is selected`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.loadTools()

        // Then
        val state = viewModel.uiState.first { it is DeveloperUiState.Ready }
        assertEquals(DeveloperUiState.Ready(MockAnswer.Real, isResumeSaved = false), state)
    }

    @Test
    fun `given an answer is selected, when the tools open again, then it is still selected`() = runTest {
        // Given
        val first = viewModel()
        first.selectAnswer(MockAnswer.ServerError)
        first.uiState.first { it is DeveloperUiState.Ready }

        // When
        val viewModel = viewModel()
        viewModel.loadTools()

        // Then
        val state = viewModel.uiState.first { it is DeveloperUiState.Ready }
        assertEquals(DeveloperUiState.Ready(MockAnswer.ServerError, isResumeSaved = false), state)
    }

    @Test
    fun `given a saved resume, when it is reset, then no copy is left`() = runTest {
        // Given
        cache().write(SavedResume(body = "{}"))
        val viewModel = viewModel()

        // When
        viewModel.resetSavedResume()

        // Then
        val state = viewModel.uiState.first { it is DeveloperUiState.Ready }
        assertEquals(DeveloperUiState.Ready(MockAnswer.Real, isResumeSaved = false), state)
        assertEquals(null, cache().read())
    }

    @Test
    fun `given a choice this build does not know, when the tools open, then the real answer is selected`() = runTest {
        // Given
        File(folder.root, "mock").writeText("Teapot")
        cache().write(SavedResume(body = "{}"))
        val viewModel = viewModel()

        // When
        viewModel.loadTools()

        // Then
        val state = viewModel.uiState.first { it is DeveloperUiState.Ready }
        assertEquals(DeveloperUiState.Ready(MockAnswer.Real, isResumeSaved = true), state)
    }
}
