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

import net.opatry.json.resume.JsonResumeHttpException
import net.opatry.resume.model.ResumeFailure
import java.io.IOException
import java.nio.channels.UnresolvedAddressException
import java.text.ParseException
import kotlinx.serialization.SerializationException

/**
 * The resume source. Still the GitHub gist; it moves to the hosted JSON Resume with #58.
 * This is the only place that knows the address.
 */
internal const val RESUME_SOURCE_URL =
    "https://gist.githubusercontent.com/opatry/0ae5c49d91a60f9351044fb8ae852095/raw/resume.json"

/** Maps what the source client throws to the typed failure the screens handle. */
internal fun Exception.toResumeFailure(): ResumeFailure = when (this) {
    // Ktor throws the second one when the address cannot be resolved, as without a connection. It is not an IOException.
    is IOException, is UnresolvedAddressException -> ResumeFailure.Network
    is JsonResumeHttpException -> ResumeFailure.Server(statusCode)
    is SerializationException, is ParseException, is IllegalArgumentException -> ResumeFailure.Unreadable
    else -> ResumeFailure.Unexpected
}
