package net.opatry.resume.ui.links

import androidx.compose.runtime.staticCompositionLocalOf
import net.opatry.resume.diagnostics.AnalyticsEvent.LinkOpen.LinkKind

/** A link the app opens outside itself. [kind] says what it leads to, for the analytics plan. */
data class ExternalLink(
    val url: String,
    val kind: LinkKind,
    val network: String? = null,
)

/** Opens the links of the resume and of the About sheet, where the screen that shows them does not know how. */
val LocalLinkOpener = staticCompositionLocalOf<(ExternalLink) -> Unit> {
    error("No link opener was provided to this screen.")
}
