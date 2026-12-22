package net.opatry.resume.diagnostics

/**
 * Where the app reports the screen in front of the user, the breadcrumbs leading to a crash, and the errors it
 * caught and carried on from.
 *
 * Breadcrumbs are short identifiers, never user data: the reports leave the device.
 */
interface AppLogger {
    /** A step the app went through, such as `"resume_loaded"`. */
    fun event(name: String, attributes: Map<String, String> = emptyMap())

    /** The screen now in front of the user, such as `"Resume"`. */
    fun screen(name: String)

    /** An error the app caught and carried on from. [where] names the code path, such as `"resume.fetch"`. */
    fun nonFatal(error: Throwable, where: String)
}

/** One line describing an event, for logs and breadcrumbs: `name key=value ...`. */
fun formatEvent(name: String, attributes: Map<String, String>): String = buildString {
    append(name)
    attributes.forEach { (key, value) -> append(' ').append(key).append('=').append(value) }
}
