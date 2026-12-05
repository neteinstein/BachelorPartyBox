package org.neteinstein.bachelorpartybox.core.model

/**
 * An entry of the Virtual section: a web app opened inside the app's web view (e.g. Quites, for
 * splitting the bill). Tools, not games. [description] is in the language the app shows content in.
 */
data class VirtualTool(
    val id: String,
    val title: String,
    val description: String,
    /** The live page loaded in the web view (https, never bundled). */
    val url: String,
    val emoji: String,
    /** Who made it: these are third-party projects, credited on the card. */
    val author: String,
    /** The languages the page itself is written in, which may not include the app's. */
    val pageLanguages: Set<AppLanguage>,
) {
    /** True when the page isn't available in [language], so the card should say what language it's in. */
    fun isForeignTo(language: AppLanguage): Boolean = language !in pageLanguages
}
