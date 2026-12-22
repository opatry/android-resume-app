package net.opatry.resume.diagnostics

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLoggerTest {

    @Test
    fun `given an event without attributes, when formatting it, then only its name is kept`() {
        // Given
        val name = "resume_loaded"

        // When
        val message = formatEvent(name, emptyMap())

        // Then
        assertEquals("resume_loaded", message)
    }

    @Test
    fun `given an event with attributes, when formatting it, then they follow its name in order`() {
        // Given
        val attributes = linkedMapOf("screen" to "Resume", "count" to "3")

        // When
        val message = formatEvent("resume_loaded", attributes)

        // Then
        assertEquals("resume_loaded screen=Resume count=3", message)
    }
}
