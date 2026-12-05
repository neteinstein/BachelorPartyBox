package org.neteinstein.bachelorpartybox.feature.digital.data

import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.DigitalGame
import org.neteinstein.bachelorpartybox.core.model.DigitalSection

/**
 * The web apps of the Digital tab. Only Quites for now: a bill splitter for the party's costs,
 * listed on https://www.pedrovicente.pt/friend-apps (made by Tiago Bahia). Its title and
 * descriptions are copied verbatim from that page (EN) and /pt/friend-apps (PT); keep them in sync
 * with the site (see AGENTS.md, "Source content").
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
