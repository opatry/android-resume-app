package net.opatry.resume.diagnostics

/**
 * What the app measures about its use. Each event answers one question of the analytics plan: an event that
 * answers none is not added. The sealed hierarchy is the only way to send one, so a free-form name cannot leak.
 */
sealed interface AnalyticsEvent {
    val name: String
    val parameters: Map<String, String>

    /** The sheet has settled with the resume on screen. [item] names the company or project, for a job or a project. */
    data class ScreenView(val screen: Screen, val item: String? = null) : AnalyticsEvent {
        override val name = "screen_view"
        override val parameters: Map<String, String> = buildMap {
            put("screen_name", screen.value)
            item?.let { put("item", it) }
        }

        enum class Screen(val value: String) {
            Profile("profile"),
            Work("work"),
            Projects("projects"),
            Skills("skills"),
            Job("job"),
            Project("project"),
            About("about"),
            Credits("credits"),
        }
    }

    /** The contact sheet opens. */
    data object ContactOpen : AnalyticsEvent {
        override val name = "contact_open"
        override val parameters: Map<String, String> = emptyMap()
    }

    /** A link is tapped. [network] names the social network, for [LinkKind.Social] only. */
    data class LinkOpen(val kind: LinkKind, val network: String? = null) : AnalyticsEvent {
        override val name = "link_open"
        override val parameters: Map<String, String> = buildMap {
            put("kind", kind.value)
            network?.let { put("network", it) }
        }

        enum class LinkKind(val value: String) {
            Mail("mail"),
            Social("social"),
            Website("website"),
            Job("job"),
            Project("project"),
            SourceCode("source_code"),
            PrivacyPolicy("privacy_policy"),
            Library("library"),
        }
    }

    /** A refresh of the resume settled. [reason] is set for [Result.Stale] and [Result.Error] only. */
    data class ResumeLoad(val result: Result, val reason: Reason? = null) : AnalyticsEvent {
        override val name = "resume_load"
        override val parameters: Map<String, String> = buildMap {
            put("result", result.value)
            reason?.let { put("reason", it.value) }
        }

        enum class Result(val value: String) {
            Updated("updated"),
            Stale("stale"),
            Empty("empty"),
            Error("error"),
        }

        enum class Reason(val value: String) {
            Network("network"),
            Server("server"),
            Unreadable("unreadable"),
            Unexpected("unexpected"),
        }
    }

    /** A language is chosen in About. */
    data class LanguageSelect(val language: Language) : AnalyticsEvent {
        override val name = "language_select"
        override val parameters: Map<String, String> = mapOf("language" to language.value)

        enum class Language(val value: String) {
            System("system"),
            English("english"),
            French("french"),
        }
    }
}

/** Sends events on. Implementations only add a destination: they never change what an event says. */
interface Analytics {
    fun track(event: AnalyticsEvent)
}

/**
 * Keeps the events as breadcrumbs, so they reach the next crash report. Screens also set the screen of the report,
 * with the name only: the item is a detail of the event, not of the screen.
 */
class AppLoggerAnalytics(private val logger: AppLogger) : Analytics {
    override fun track(event: AnalyticsEvent) {
        when (event) {
            is AnalyticsEvent.ScreenView -> logger.screen(event.screen.value)
            is AnalyticsEvent.ContactOpen,
            is AnalyticsEvent.LinkOpen,
            is AnalyticsEvent.ResumeLoad,
            is AnalyticsEvent.LanguageSelect -> logger.event(event.name, event.parameters)
        }
    }
}
