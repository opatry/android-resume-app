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


package net.opatry.resume.model

/** Outcome of asking the source for the resume. Failures are typed so the screen can say what went wrong. */
sealed interface ResumeRefresh {
    /** The source answered a resume, or confirmed the saved one. This is the resume to show. */
    data class Updated(val resume: Resume) : ResumeRefresh

    /** The source answered a document with nothing in it. The saved copy, if any, is kept. */
    data object Empty : ResumeRefresh

    data class Failed(val failure: ResumeFailure) : ResumeRefresh
}

sealed interface ResumeFailure {
    /** No connection, or the request timed out. */
    data object Network : ResumeFailure

    /** The source answered, but not with a success status. */
    data class Server(val statusCode: Int) : ResumeFailure

    /** The source answered with something that is not a JSON Resume. */
    data object Unreadable : ResumeFailure

    /** Anything else; the cause is logged. */
    data object Unexpected : ResumeFailure
}
