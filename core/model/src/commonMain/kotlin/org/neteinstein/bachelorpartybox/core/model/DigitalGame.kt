package org.neteinstein.bachelorpartybox.core.model

/** The groups of the Digital tab, in display order: games first, then party helpers. */
enum class DigitalSection { GAMES, HELPERS, }

/**
 * A web app opened inside the app's web view, on the Digital tab: Moral Hazard (a game) and Quites
 * (a bill splitter from pedrovicente.pt/friend-apps). [iconKey] is a stable key the UI maps to a
 * bundled icon, so this model stays free of Compose types. [author] is set for apps made by
 * someone else, credited on the card.
 */
data class DigitalGame(
    val id: String,
    val title: String,
    val description: String,
    val playUrl: String,
    val section: DigitalSection,
    val minPlayers: Int?,
    val maxPlayers: Int?,
    val iconKey: String,
    val author: String? = null,
)
