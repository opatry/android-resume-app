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

package net.opatry.resume.data

import kotlinx.coroutines.CancellationException
import net.opatry.json.resume.JsonResumeClient
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.model.ResumeLoad

class ResumeRepository(
    private val client: JsonResumeClient,
    private val logger: AppLogger,
) {
    /** Fetches the resume and maps it to the display model. Never throws for a failed load. */
    suspend fun loadResume(): ResumeLoad = try {
        ResumeLoad.Loaded(client.fetch(RESUME_SOURCE_URL).toResume())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        logger.nonFatal(error, "resume.fetch")
        ResumeLoad.Failed(error.toResumeFailure())
    }
}
