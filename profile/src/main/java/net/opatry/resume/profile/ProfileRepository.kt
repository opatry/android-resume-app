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

package net.opatry.resume.profile

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.opatry.kravatar.Gravatar
import net.opatry.kravatar.GravatarEntry
import net.opatry.kravatar.GravatarProfile
import java.io.File
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

interface IProfile {
    val displayName: String
    val imageUrl : String
}

interface IProfileRepository {
    fun interface Provider {
        fun provideProfileRepository(): IProfileRepository
    }
    suspend fun getProfile() : IProfile
}

@Throws(JsonSyntaxException::class)
private fun gravatarProfileFromJson(profileJson: String) = Gson().fromJson(profileJson, GravatarProfile::class.java)!!

private data class GravatarProfileImpl(private val gravatar: Gravatar, private val gravatarEntry: GravatarEntry) : IProfile {
    override val displayName: String
        get() = gravatarEntry.displayName
    override val imageUrl
        get() = gravatar.imageUrl()
}

class GravatarProfileRepository(private val profileFile: File) : IProfileRepository {

    override suspend fun getProfile(): IProfile = withContext(Dispatchers.IO) {
        val gravatar = getGravatar(Date())
        val hasCache = profileFile.exists()
        val profileUrl = if (hasCache) "file://${profileFile.absolutePath}" else gravatar.profileUrl()
        val profileJson = URL(profileUrl).readText()
        if (!hasCache) {
            profileFile.writeText(profileJson)
        }
        GravatarProfileImpl(gravatar, gravatarProfileFromJson(profileJson).entry.first())
    }

    private fun getGravatar(date: Date): Gravatar {
        val calendar = Calendar.getInstance().apply { time = date }
        val month = calendar.get(Calendar.MONTH)
        val weekOfYear = calendar.get(Calendar.WEEK_OF_YEAR)
        val year = calendar.get(Calendar.YEAR)

        val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fun getWeek(dateStr: String) = calendar.apply { time = dateFormatter.parse(dateStr) }.get(Calendar.WEEK_OF_YEAR)

        val qualifier = when {
            // Movember
            month == Calendar.NOVEMBER -> "+movember"
            // St Patrick (March 17th)
            weekOfYear == getWeek("$year-03-17") -> "+stpatrick"
            // Christmas (December 24th)
            //weekOfYear == getWeek("$year-12-24") -> "+christmas"
            // Regular
            else -> ""
        }
        return Gravatar("olivier.patry@gmail.com", qualifier)
    }
}
