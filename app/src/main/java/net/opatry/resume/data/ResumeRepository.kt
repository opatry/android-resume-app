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

import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import net.opatry.json.resume.FetchResult
import net.opatry.json.resume.JsonResumeClient
import net.opatry.json.resume.JsonResumeJson
import net.opatry.json.resume.model.JsonResume
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.model.Resume
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.model.ResumeRefresh

/**
 * The resume the screens show, kept on the device. The saved copy is the single source of truth: a refresh
 * writes through it, and only a readable, non-empty answer replaces it.
 */
class ResumeRepository(
    private val client: JsonResumeClient,
    private val sourceUrl: ResumeSourceUrl,
    private val ownProjectUrl: OwnProjectUrl,
    private val cache: ResumeCache,
    private val logger: AppLogger,
) {
    /** The saved copy, or null when there is none or it cannot be read. The cause is logged. */
    suspend fun savedResume(): Resume? = readSaved()?.resume

    /**
     * Asks the source for the resume, conditionally when a copy is saved. Never throws for a failed refresh:
     * the saved copy stays as it is then.
     */
    suspend fun refresh(): ResumeRefresh = try {
        val saved = readSaved()
        when (val answer = client.fetch(sourceUrl.value, saved?.etag, saved?.lastModified)) {
            // A 304 confirms the saved copy. Without one to confirm, the answer is a server failure.
            FetchResult.NotModified -> if (saved == null) {
                ResumeRefresh.Failed(ResumeFailure.Server(HttpStatusCode.NotModified.value))
            } else {
                ResumeRefresh.Updated(saved.resume)
            }

            is FetchResult.Fetched -> keep(answer)
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        logger.nonFatal(error, "resume.fetch")
        ResumeRefresh.Failed(error.toResumeFailure())
    }

    /** Decodes a fresh answer before anything is saved, so an unreadable or empty one leaves the saved copy alone. */
    private suspend fun keep(answer: FetchResult.Fetched): ResumeRefresh {
        val resume = JsonResumeJson.decodeFromString<JsonResume>(answer.body).toResume(
            ownProjectUrl,
            onUnreadableDate = { logger.nonFatal(it, "resume.date") },
        )
        if (resume.isEmpty) return ResumeRefresh.Empty
        try {
            cache.write(SavedResume(etag = answer.etag, lastModified = answer.lastModified, body = answer.body))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            // The fresh resume is still shown; it is only not kept for the next start.
            logger.nonFatal(error, "resume.cache.write")
        }
        return ResumeRefresh.Updated(resume)
    }

    /** A copy that cannot be read is treated as missing, and the cause is logged. */
    private suspend fun readSaved(): SavedCopy? = try {
        cache.read()?.let { copy ->
            SavedCopy(
                etag = copy.etag,
                lastModified = copy.lastModified,
                resume = JsonResumeJson.decodeFromString<JsonResume>(copy.body).toResume(
                    ownProjectUrl,
                    // Already logged when this copy was fetched.
                    onUnreadableDate = {},
                ),
            )
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        logger.nonFatal(error, "resume.cache.read")
        null
    }

    private class SavedCopy(val etag: String?, val lastModified: String?, val resume: Resume)
}
