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

package net.opatry.kravatar

import net.opatry.utils.md5

data class GravatarProfile(val entry: List<GravatarEntry>)

data class GravatarEntry(val id: String, val hash: String, val profileUrl: String, val preferredUsername: String, val name: GravatarName, val displayName: String)

data class GravatarName(val givenName: String, val familyName: String, val formatted: String)

data class Gravatar(val email: String, val qualifier: String = "", val fallback: GravatarFallback = GravatarFallback.MYSTERY_PERSON) {
    val hash: String by lazy { email.replaceFirst("@", "$qualifier@").md5() }

    @UseExperimental(ExperimentalUnsignedTypes::class)
    @Suppress("EXPERIMENTAL_UNSIGNED_LITERALS")
    fun imageUrl(size: UInt = 512u) = "$URL_ROOT/avatar/$hash?s=$size&d=${fallback.url()}"

    fun profileUrl(format: String = ".json") = "$URL_ROOT/${email.md5()}$format"

    companion object {
        const val URL_ROOT = "https://www.gravatar.com"

        enum class GravatarFallback {
            /**
             * Do not load any image if none is associated with the email hash, instead return an HTTP 404 (File Not Found) response
             */
            HTTP_404,
            /**
             * Mystery-person a simple, cartoon-style silhouetted outline of a person (does not vary by email hash)
             */
            MYSTERY_PERSON,
            /**
             * A geometric pattern based on an email hash
             */
            IDENTICON,
            /**
             * A generated 'monster' with different colors, faces, etc
             */
            MONSTERID,
            /**
             * Generated faces with differing features and backgrounds
             */
            WAVATAR,
            /**
             * Awesome generated, 8-bit arcade-style pixelated faces
             */
            RETRO,
            /**
             * A generated robot with different colors, faces, etc
             */
            ROBOHASH,
            /**
             * A transparent PNG image (border added to HTML below for demonstration purposes)
             */
            BLANK
        }

        fun GravatarFallback.url() = when(this) {
            GravatarFallback.HTTP_404 -> "404"
            GravatarFallback.MYSTERY_PERSON -> "mp"
            GravatarFallback.IDENTICON -> "identicon"
            GravatarFallback.MONSTERID -> "monsterid"
            GravatarFallback.WAVATAR -> "wavatar"
            GravatarFallback.RETRO -> "retro"
            GravatarFallback.ROBOHASH -> "robohash"
            else -> "blank"
        }
    }
}
