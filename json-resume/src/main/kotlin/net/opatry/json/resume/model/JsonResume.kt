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

package net.opatry.json.resume.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import java.util.Date

/**
 * JSON Resume
 * @property schema link to the version of the schema that can validate the resume
 * @property basics Specify your basic information
 * @property work Specify career history
 * @property volunteer Specify any volunteer positions you have held
 * @property education Specify your educational history
 * @property awards Specify any awards you have received throughout your professional career
 * @property certificates Specify any certificates you have received throughout your professional career
 * @property publications Specify your publications through your career
 * @property skills List out your professional skill-set
 * @property languages List any other languages you speak
 * @property interests List any other interests you have
 * @property references List references you have received
 * @property projects Specify career projects
 * @property meta The schema version and any other tooling configuration lives here
 *
 * @link https://jsonresume.org/schema/
 */
@Serializable
data class JsonResume(
    @SerialName("\$schema")
    val schema: String? = null,
    @SerialName("basics")
    val basics: Basics? = null,
    @SerialName("work")
    val work: List<Work>? = null,
    @SerialName("volunteer")
    val volunteer: List<Volunteer>? = null,
    @SerialName("education")
    val education: List<Education>? = null,
    @SerialName("awards")
    val awards: List<Award>? = null,
    @SerialName("certificates")
    val certificates: List<Certificate>? = null,
    @SerialName("publications")
    val publications: List<Publication>? = null,
    @SerialName("skills")
    val skills: List<Skill>? = null,
    @SerialName("languages")
    val languages: List<Language>? = null,
    @SerialName("interests")
    val interests: List<Interest>? = null,
    @SerialName("references")
    val references: List<Reference>? = null,
    @SerialName("projects")
    val projects: List<Project>? = null,
    @SerialName("meta")
    val meta: JsonObject? = null, // FIXME Meta as described by official Schema doesn't match website `"meta": { "theme": "elegant" }` usage
) {
    /**
     * Specify your basic information
     *
     * @property name e.g. Thomas Anderson
     * @property label e.g. Web Developer
    //     * @property image URL (as per RFC 3986) to a image in JPEG or PNG format
     * @property picture URL (as per RFC 3986) to a image in JPEG or PNG format
     * @property email e.g. thomas@gmail.com
     * @property phone Phone numbers are stored as strings so use any format you like, e.g. 712-117-2923
    //     * @property url URL (as per RFC 3986) to your website, e.g. personal homepage
     * @property website URL (as per RFC 3986) to your website, e.g. personal homepage
     * @property summary Write a short 2-3 sentence biography about yourself
     * @property location
     * @property profiles Specify any number of social networks that you participate in
     */
    @Serializable
    data class Basics(
        @SerialName("name")
        val name: String? = null,
        @SerialName("label")
        val label: String? = null,
//        @SerialName("image")
//        val image: String? = null,
        @SerialName("picture")
        val picture: String? = null, // FIXME not part of schema, but this is what is used by JSON Resume website
        @SerialName("email")
        val email: String? = null,
        @SerialName("phone")
        val phone: String? = null,
//        @SerialName("url")
//        val url: String? = null,
        @SerialName("website")
        val website: String? = null, // FIXME not part of schema, but this is what is used by JSON Resume website
        @SerialName("summary")
        val summary: String? = null,
        @SerialName("location")
        val location: Location? = null,
        @SerialName("profiles")
        val profiles: List<Profile>? = null,
    )

    /**
     * Specify location information
     *
     * @property address To add multiple address lines, use
     *                  For example,1234 Glücklichkeit Straße
     *                  Hinterhaus 5. Etage li.
     * @property postalCode
     * @property city
     * @property countryCode code as per ISO-3166-1 ALPHA-2, e.g. US, AU, IN
     * @property region The general region where you live. Can be a US state, or a province, for instance.
     */
    @Serializable
    data class Location(
        @SerialName("address")
        val address: String? = null,
        @SerialName("postalCode")
        val postalCode: String? = null,
        @SerialName("city")
        val city: String? = null,
        @SerialName("countryCode")
        val countryCode: String? = null,
        @SerialName("region")
        val region: String? = null,
    )

    /**
     * Specify any number of social networks that you participate in
     *
     * @property network e.g. Facebook or Twitter
     * @property username e.g. neutralthoughts
     * @property url e.g. http://twitter.example.com/neutralthoughts
     */
    @Serializable
    data class Profile(
        @SerialName("network")
        val network: String? = null,
        @SerialName("username")
        val username: String? = null,
        @SerialName("url")
        val url: String? = null,
    )

    /**
     * Specify career history
     *
    //     * @property name e.g. Facebook
     * @property company e.g. Facebook
     * @property location e.g. Menlo Park, CA
     * @property description e.g. Social Media Company
     * @property position e.g. Software Engineer
    //     * @property url e.g. http://facebook.example.com
     * @property website e.g. http://facebook.example.com
     * @property startDate
     * @property endDate
     * @property summary Give an overview of your responsibilities at the company
     * @property highlights Specify multiple accomplishments
     */
    @Serializable
    data class Work(
//        @SerialName("name")
//        val name: String? = null,
        @SerialName("company")
        val company: String? = null, // FIXME not part of schema, but this is what is used by JSON Resume website
        @SerialName("location")
        val location: String? = null,
        @SerialName("description")
        val description: String? = null,
        @SerialName("position")
        val position: String? = null,
//        @SerialName("url")
//        val url: String? = null,
        @SerialName("website")
        val website: String? = null, // FIXME not part of schema, but this is what is used by JSON Resume website
        @Serializable(with = DateSerializer::class)
        @SerialName("startDate")
        val startDate: Date? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("endDate")
        val endDate: Date? = null,
        @SerialName("summary")
        val summary: String? = null,
        @SerialName("highlights")
        val highlights: List<String>? = null,
    )

    /**
     * Specify any volunteer positions you have held
     *
     * @property organization e.g. Facebook
     * @property position e.g. Software Engineer
     * @property url e.g. http://facebook.example.com
     * @property startDate
     * @property endDate
     * @property summary Give an overview of your responsibilities at the company
     * @property highlights Specify accomplishments and achievements
     */
    @Serializable
    data class Volunteer(
        @SerialName("organization")
        val organization: String? = null,
        @SerialName("position")
        val position: String? = null,
        @SerialName("url")
        val url: String? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("startDate")
        val startDate: Date? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("endDate")
        val endDate: Date? = null,
        @SerialName("summary")
        val summary: String? = null,
        @SerialName("highlights")
        val highlights: List<String>? = null,
    )

    /**
     * Specify your educational history
     *
     * @property institution e.g. Massachusetts Institute of Technology
     * @property url e.g. http://facebook.example.com
     * @property area e.g. Arts
     * @property studyType e.g. Bachelor
     * @property startDate
     * @property endDate
    //     * @property score grade point average, e.g. 3.67/4.0
     * @property gpa grade point average, e.g. 3.67/4.0
     * @property courses List notable courses/subjects
     */
    @Serializable
    data class Education(
        /** e.g. Massachusetts Institute of Technology */
        @SerialName("institution")
        val institution: String? = null,
        /** e.g. http://facebook.example.com */
        @SerialName("url")
        val url: String? = null,
        /** e.g. Arts */
        @SerialName("area")
        val area: String? = null,
        /** e.g. Bachelor */
        @SerialName("studyType")
        val studyType: String? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("startDate")
        val startDate: Date? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("endDate")
        val endDate: Date? = null,
        /** grade point average, e.g. 3.67/4.0 */
//        @SerialName("score")
//        val score: String? = null,
        @SerialName("gpa")
        val gpa: String? = null, // FIXME not part of schema, but this is what is used by JSON Resume website
        /** List notable courses/subjects */
        @SerialName("courses")
        val courses: List<String>? = null,
    )

    /**
     * Specify any awards you have received throughout your professional career
     *
     * @property title e.g. One of the 100 greatest minds of the century
     * @property date
     * @property awarder e.g. Time Magazine
     * @property summary e.g. Received for my work with Quantum Physics
     */
    @Serializable
    data class Award(
        @SerialName("title")
        val title: String? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("date")
        val date: Date? = null,
        @SerialName("awarder")
        val awarder: String? = null,
        @SerialName("summary")
        val summary: String? = null,
    )

    /**
     * Specify any certificates you have received throughout your professional career
     *
     * @property name e.g. Certified Kubernetes Administrator
     * @property date
     * @property url e.g. http://example.com
     * @property issuer e.g. CNCF
     */
    @Serializable
    data class Certificate(
        @SerialName("name")
        val name: String? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("date")
        val date: Date? = null,
        @SerialName("url")
        val url: String? = null,
        @SerialName("issuer")
        val issuer: String? = null,
    )

    /**
     * Specify your publications through your career
     *
     * @property name e.g. The World Wide Web
     * @property publisher e.g. IEEE, Computer Magazine
     * @property releaseDate
     * @property url e.g. http://www.computer.org.example.com/csdl/mags/co/1996/10/rx069-abs.html
     * @property summary Short summary of publication. e.g. Discussion of the World Wide Web, HTTP, HTML.
     */
    @Serializable
    data class Publication(
        /** e.g. The World Wide Web */
        @SerialName("name")
        val name: String? = null,
        /** e.g. IEEE, Computer Magazine */
        @SerialName("publisher")
        val publisher: String? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("releaseDate")
        val releaseDate: Date? = null,
        /** e.g. http://www.computer.org.example.com/csdl/mags/co/1996/10/rx069-abs.html */
        @SerialName("url")
        val url: String? = null,
        /** Short summary of publication. e.g. Discussion of the World Wide Web, HTTP, HTML. */
        @SerialName("summary")
        val summary: String? = null,
    )

    /**
     * List out your professional skill-set
     *
     * @property name e.g. Web Development
     * @property level e.g. Master
     * @property keywords List some keywords pertaining to this skill
     */
    @Serializable
    data class Skill(
        @SerialName("name")
        val name: String? = null,
        @SerialName("level")
        val level: String? = null,
        @SerialName("keywords")
        val keywords: List<String>? = null,
    )

    /**
     * List any other languages you speak
     *
     * @property language e.g. English, Spanish
     * @property fluency e.g. Fluent, Beginner
     */
    @Serializable
    data class Language(
        @SerialName("language")
        val language: String? = null,
        @SerialName("fluency")
        val fluency: String? = null,
    )

    /**
     * List any other interests you have
     *
     * @property name e.g. Philosophy
     * @property keywords List some keywords pertaining to this interest
     */
    @Serializable
    data class Interest(
        @SerialName("name")
        val name: String? = null,
        @SerialName("keywords")
        val keywords: List<String>? = null,
    )

    /**
     * List references you have received
     *
     * @property name e.g. Timothy Cook
     * @property reference e.g. Joe blogs was a great employee, who turned up to work at least once a week. He exceeded my expectations when it came to doing nothing.
     */
    @Serializable
    data class Reference(
        @SerialName("name")
        val name: String? = null,
        @SerialName("reference")
        val reference: String? = null,
    )

    /**
     * Specify career projects
     *
     * @property name e.g. The World Wide Web
     * @property description Short summary of project. e.g. Collated works of 2017.
     * @property highlights Specify multiple features
     * @property keywords Specify special elements involved
     * @property startDate
     * @property endDate
     * @property url e.g. http://www.computer.org/csdl/mags/co/1996/10/rx069-abs.html
     * @property roles Specify your role on this project or in company
     * @property entity Specify the relevant company/entity affiliations e.g. 'greenpeace', 'corporationXYZ'
     * @property type e.g. 'volunteering', 'presentation', 'talk', 'application', 'conference'
     */
    @Serializable
    data class Project(
        @SerialName("name")
        val name: String? = null,
        @SerialName("description")
        val description: String? = null,
        @SerialName("highlights")
        val highlights: List<String>? = null,
        @SerialName("keywords")
        val keywords: List<String>? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("startDate")
        val startDate: Date? = null,
        @Serializable(with = DateSerializer::class)
        @SerialName("endDate")
        val endDate: Date? = null,
        @SerialName("url")
        val url: String? = null,
        @SerialName("roles")
        val roles: List<String>? = null,
        @SerialName("entity")
        val entity: String? = null,
        @SerialName("type")
        val type: String? = null,
    )

    /**
     * The schema version and any other tooling configuration lives here
     *
     * @property canonical URL (as per RFC 3986) to latest version of this document
     * @property version A version field which follows semver - e.g. v1.0.0
     * @property lastModified Using ISO 8601 with YYYY-MM-DDThh:mm:ss
     * @link https://jsonresume.org/schema/
     */
    @Serializable
    data class Meta(
        @SerialName("canonical")
        val canonical: String? = null,
        @SerialName("version")
        val version: String? = null,
        @SerialName("lastModified")
        val lastModified: String? = null,
    )
}
