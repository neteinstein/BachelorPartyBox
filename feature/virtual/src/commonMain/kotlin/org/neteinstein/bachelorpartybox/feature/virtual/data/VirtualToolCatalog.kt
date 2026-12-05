package org.neteinstein.bachelorpartybox.feature.virtual.data

import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.VirtualTool

/**
 * The web apps of the Virtual section. They are other people's projects: the app loads the live
 * page and copies none of its code.
 *
 * - Quites (https://tnbahia.github.io/quites/, by Tiago Bahia, MIT, code at github.com/tnbahia/quites)
 *   splits a group's expenses. The page is in European Portuguese only, and keeps the group in the
 *   browser's localStorage. Its Portuguese description is the page's own meta description; the
 *   English one translates it.
 */
internal object VirtualToolCatalog {
    private class Entry(
        val id: String,
        val title: String,
        val url: String,
        val emoji: String,
        val author: String,
        val pageLanguages: Set<AppLanguage>,
        val description: Map<AppLanguage, String>,
    )

    private val entries =
        listOf(
            Entry(
                id = "quites",
                title = "Quites",
                url = "https://tnbahia.github.io/quites/",
                emoji = "🧾",
                author = "Tiago Bahia",
                pageLanguages = setOf(AppLanguage.PT),
                description =
                    mapOf(
                        AppLanguage.EN to
                            "Split expenses with friends and find out who pays whom. It runs in your browser: no account, " +
                            "no server, your data stays with you.",
                        AppLanguage.PT to
                            "Divide despesas com amigos e descobre quem paga a quem. Corre no teu browser: sem conta, " +
                            "sem servidor, os dados ficam contigo.",
                    ),
            ),
        )

    fun tools(language: AppLanguage): List<VirtualTool> =
        entries.map { e ->
            VirtualTool(
                id = e.id,
                title = e.title,
                description = e.description.getValue(language),
                url = e.url,
                emoji = e.emoji,
                author = e.author,
                pageLanguages = e.pageLanguages,
            )
        }
}
