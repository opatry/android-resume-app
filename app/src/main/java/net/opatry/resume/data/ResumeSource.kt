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
import java.time.DateTimeException
import kotlinx.serialization.SerializationException

/**
 * Where the resume is fetched from. Built from `resume_source_url` in `res/values/urls.xml`, which a build type
 * can override, so the repository never hard-codes the address.
 */
@JvmInline
value class ResumeSourceUrl(val value: String)

/**
 * How the resume links to this app, so that the app does not list itself among the projects. Built from
 * `github_url` in `res/values/urls.xml`.
 */
@JvmInline
value class OwnProjectUrl(val value: String)

/** Maps what the source client throws to the typed failure the screens handle. */
internal fun Exception.toResumeFailure(): ResumeFailure = when (this) {
    // Ktor throws the second one when the address cannot be resolved, as without a connection. It is not an IOException.
    is IOException, is UnresolvedAddressException -> ResumeFailure.Network
    is JsonResumeHttpException -> ResumeFailure.Server(statusCode)
    is SerializationException, is DateTimeException, is IllegalArgumentException -> ResumeFailure.Unreadable
    else -> ResumeFailure.Unexpected
}
