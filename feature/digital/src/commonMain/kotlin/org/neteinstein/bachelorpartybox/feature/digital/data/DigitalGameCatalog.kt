package org.neteinstein.bachelorpartybox.feature.digital.data

import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.DigitalGame
import org.neteinstein.bachelorpartybox.core.model.DigitalSection

/**
 * The web apps of the Digital tab, in display order.
 * - Moral Hazard (https://moral-hazard.pedrovicente.pt/), dark-humour games by Pedro Vicente. It
 *   isn't listed on pedrovicente.pt yet, so its descriptions are the first sentence of the app's own
 *   "Fine print" text, in English and Portuguese, copied verbatim.
 * - Quites, a bill splitter for the party's costs, listed on https://www.pedrovicente.pt/friend-apps
 *   (made by Tiago Bahia). Its title and descriptions are copied verbatim from that page (EN) and
 *   /pt/friend-apps (PT).
 * Keep them in sync with their sources (see AGENTS.md, "Source content").
 *
 * This is the fallback: once pedrovicente.pt's feed (RemoteDigitalCatalog.kt) lists at least one
 * valid app, the feed's list replaces this one.
 */
internal object DigitalGameCatalog {
    private class Entry(
        val id: String,
        val title: String,
        val author: String?,
        val playUrl: String,
        val section: DigitalSection,
        val iconKey: String,
        val description: Map<AppLanguage, String>,
    )

    private val entries =
        listOf(
            Entry(
                id = "moral-hazard",
                title = "Moral Hazard",
                author = null,
                playUrl = "https://moral-hazard.pedrovicente.pt/",
                section = DigitalSection.GAMES,
                iconKey = "moral-hazard",
                description =
                    mapOf(
                        AppLanguage.EN to "Moral Hazard is a collection of dark-humour games.",
                        AppLanguage.PT to "O Moral Hazard é uma coleção de jogos de humor negro.",
                    ),
            ),
            Entry(
                id = "quites",
                title = "Quites",
                author = "Tiago Bahia",
                playUrl = "https://tnbahia.github.io/quites/",
                section = DigitalSection.HELPERS,
                iconKey = "quites",
                description =
                    mapOf(
                        AppLanguage.EN to "Be wise when splitting bills.",
                        AppLanguage.PT to "Divide as contas com cabeça.",
                    ),
            ),
        )

    /** The author credited for a bundled app, used when the feed lists the same app without one. */
    fun authorOf(id: String): String? = entries.firstOrNull { it.id == id }?.author

    fun games(language: AppLanguage): List<DigitalGame> =
        entries.map { e ->
            DigitalGame(
                id = e.id,
                title = e.title,
                description = e.description.getValue(language),
                playUrl = e.playUrl,
                section = e.section,
                minPlayers = null,
                maxPlayers = null,
                iconKey = e.iconKey,
                author = e.author,
            )
        }
}
