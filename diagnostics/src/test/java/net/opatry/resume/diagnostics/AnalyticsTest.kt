package net.opatry.resume.diagnostics

import net.opatry.resume.diagnostics.AnalyticsEvent.ContactOpen
import net.opatry.resume.diagnostics.AnalyticsEvent.LanguageSelect
import net.opatry.resume.diagnostics.AnalyticsEvent.LinkOpen
import net.opatry.resume.diagnostics.AnalyticsEvent.ResumeLoad
import net.opatry.resume.diagnostics.AnalyticsEvent.ScreenView
import org.junit.Assert.assertEquals
import org.junit.Test

class AnalyticsTest {

    @Test
    fun `given a job screen, when tracking it, then the item names the company`() {
        // Given
        val event = ScreenView(ScreenView.Screen.Job, item = "Acme")

        // When
        val parameters = event.parameters

        // Then
        assertEquals("screen_view", event.name)
        assertEquals(mapOf("screen_name" to "job", "item" to "Acme"), parameters)
    }

    @Test
    fun `given a section screen, when tracking it, then no item is sent`() {
        // Given
        val event = ScreenView(ScreenView.Screen.Work)

        // When
        val parameters = event.parameters

        // Then
        assertEquals(mapOf("screen_name" to "work"), parameters)
    }

    @Test
    fun `given the contact sheet, when it opens, then only its name is sent`() {
        // Given
        val event = ContactOpen

        // When
        val name = event.name

        // Then
        assertEquals("contact_open", name)
        assertEquals(emptyMap<String, String>(), event.parameters)
    }

    @Test
    fun `given a social link, when it is opened, then its kind and network are sent`() {
        // Given
        val event = LinkOpen(LinkOpen.LinkKind.Social, network = "GitHub")

        // When
        val parameters = event.parameters

        // Then
        assertEquals(mapOf("kind" to "social", "network" to "GitHub"), parameters)
    }

    @Test
    fun `given a mail link, when it is opened, then no network is sent`() {
        // Given
        val event = LinkOpen(LinkOpen.LinkKind.Mail)

        // When
        val parameters = event.parameters

        // Then
        assertEquals(mapOf("kind" to "mail"), parameters)
    }

    @Test
    fun `given a stale resume, when it settles, then the reason is sent with the result`() {
        // Given
        val event = ResumeLoad(ResumeLoad.Result.Stale, ResumeLoad.Reason.Network)

        // When
        val parameters = event.parameters

        // Then
        assertEquals(mapOf("result" to "stale", "reason" to "network"), parameters)
    }

    @Test
    fun `given an updated resume, when it settles, then no reason is sent`() {
        // Given
        val event = ResumeLoad(ResumeLoad.Result.Updated)

        // When
        val parameters = event.parameters

        // Then
        assertEquals(mapOf("result" to "updated"), parameters)
    }

    @Test
    fun `given a language chosen in about, when it is selected, then its value is sent`() {
        // Given
        val event = LanguageSelect(LanguageSelect.Language.French)

        // When
        val parameters = event.parameters

        // Then
        assertEquals(mapOf("language" to "french"), parameters)
    }

    @Test
    fun `given a screen view, when tracked by the logger, then the screen is set without the item`() {
        // Given
        val logger = RecordingLogger()
        val analytics = AppLoggerAnalytics(logger)

        // When
        analytics.track(ScreenView(ScreenView.Screen.Job, item = "Acme"))

        // Then
        assertEquals(listOf("screen:job"), logger.lines)
    }

    @Test
    fun `given a link opened, when tracked by the logger, then it is a breadcrumb with its attributes`() {
        // Given
        val logger = RecordingLogger()
        val analytics = AppLoggerAnalytics(logger)

        // When
        analytics.track(LinkOpen(LinkOpen.LinkKind.Website))

        // Then
        assertEquals(listOf("event:link_open kind=website"), logger.lines)
    }

    private class RecordingLogger : AppLogger {
        val lines = mutableListOf<String>()

        override fun event(name: String, attributes: Map<String, String>) {
            lines += formatEvent(name, attributes).let { "event:$it" }
        }

        override fun screen(name: String) {
            lines += "screen:$name"
        }

        override fun nonFatal(error: Throwable, where: String) = Unit
    }
}
