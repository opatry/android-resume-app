package net.opatry.resume.presentation.navigation

import net.opatry.resume.diagnostics.AnalyticsEvent.ScreenView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScreenViewsTest {

    @Test
    fun `given the work tab, when it is measured, then it is the work screen with no item`() {
        // Given
        val route = Route.Work

        // When
        val view = route.screenView()

        // Then
        assertEquals(ScreenView(ScreenView.Screen.Work), view)
    }

    @Test
    fun `given the about screen, when it is measured, then it is the about screen`() {
        // Given
        val route = Route.About

        // When
        val view = route.screenView()

        // Then
        assertEquals(ScreenView(ScreenView.Screen.About), view)
    }

    @Test
    fun `given a job, when it is measured, then it is left to its page, which names the company`() {
        // Given
        val route = Route.Job(index = 1)

        // When
        val view = route.screenView()

        // Then
        assertNull(view)
    }

    @Test
    fun `given the developer tools, when they open, then they are not measured`() {
        // Given
        val route = Route.Developer

        // When
        val view = route.screenView()

        // Then
        assertNull(view)
    }

    @Test
    fun `given the profile screen, when it is measured, then it is the profile screen`() {
        // Given
        val route = Route.Profile

        // When
        val view = route.screenView()

        // Then
        assertEquals(ScreenView(ScreenView.Screen.Profile), view)
    }

    @Test
    fun `given the projects screen, when it is measured, then it is the projects screen`() {
        // Given
        val route = Route.Projects

        // When
        val view = route.screenView()

        // Then
        assertEquals(ScreenView(ScreenView.Screen.Projects), view)
    }

    @Test
    fun `given the skills screen, when it is measured, then it is the skills screen`() {
        // Given
        val route = Route.Skills

        // When
        val view = route.screenView()

        // Then
        assertEquals(ScreenView(ScreenView.Screen.Skills), view)
    }

    @Test
    fun `given the credits screen, when it is measured, then it is the credits screen`() {
        // Given
        val route = Route.Credits

        // When
        val view = route.screenView()

        // Then
        assertEquals(ScreenView(ScreenView.Screen.Credits), view)
    }
}
