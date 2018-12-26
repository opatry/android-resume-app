/*
 Copyright 2018 Olivier Patry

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

interface IProfileRepository {
    // FIXME shouldn't be flagged Gravatar, need to define a more generic API
    suspend fun loadGravatarProfile() : GravatarEntry
    // FIXME really part of this API or from the generic profile API to come
    fun getProfileImageUrl() : String
}

@Throws(JsonSyntaxException::class)
private fun gravatarProfileFromJson(profileJson: String) = Gson().fromJson(profileJson, GravatarProfile::class.java)!!

class GravatarProfileRepository(private val profileFile: File) : IProfileRepository {

    val gravatar = getGravatar(Date())

    override suspend fun loadGravatarProfile() = withContext(Dispatchers.IO) {
        val hasCache = profileFile.exists()
        val profileUrl = if (hasCache) "file://${profileFile.absolutePath}" else gravatar.profileUrl()
        val profileJson = URL(profileUrl).readText()
        if (!hasCache) {
            profileFile.writeText(profileJson)
        }
        gravatarProfileFromJson(profileJson)
    }.entry.first()

    override fun getProfileImageUrl() = gravatar.imageUrl()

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
