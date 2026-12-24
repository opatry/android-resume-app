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

package net.opatry.resume.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import net.opatry.resume.R
import net.opatry.resume.model.Language
import net.opatry.resume.model.Location
import net.opatry.resume.model.MonthYear
import net.opatry.resume.model.Period
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** "Mar 2019" in the locale of the device, or "2019" when the month is unknown. */
fun MonthYear.format(locale: Locale = Locale.getDefault()): String =
    month?.let { YearMonth.of(year, it).format(DateTimeFormatter.ofPattern("MMM yyyy", locale)) } ?: year.toString()

/** "Mar 2019 - Sep 2024", or "Mar 2019 - Present" for a span that is still running. */
@Composable
fun Period.label(): String {
    val present = stringResource(R.string.present)
    return listOfNotNull(start?.format(), end?.format() ?: present).joinToString(" - ")
}

/** The same span without its months, for what is only worth its years. */
fun Period.inYears(): Period = Period(start = start?.copy(month = null), end = end?.copy(month = null))

/** "Nantes, France", with the country in the language of the device. */
fun Location.format(locale: Locale = Locale.getDefault()): String {
    val country = countryCode?.let { Locale.forLanguageTag("und-$it").getDisplayCountry(locale) }
    return listOfNotNull(city, country?.ifEmpty { countryCode }).joinToString(", ")
}

/** "English (fluent)", or "French" alone when its fluency goes without saying. */
fun Language.format(): String = if (fluency == null) name else "$name (${fluency.decapitalizeWord()})"

/** A level such as "C1" keeps its capital. */
private fun String.decapitalizeWord(): String =
    if (getOrNull(1)?.isLowerCase() == true) replaceFirstChar { it.lowercase() } else this
