package org.neteinstein.bachelorpartybox.feature.digital.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.DigitalGame
import org.neteinstein.bachelorpartybox.core.model.DigitalSection

/**
 * Where pedrovicente.pt publishes the web apps Bachelor Party Box lists (neteinstein/neteinstein.org,
 * `src/pages/[showcase]/digital-games.json.ts`).
 */
const val DIGITAL_CATALOG_URL = "https://www.pedrovicente.pt/bachelor-party-box/digital-games.json"

/** The feed's format version this app reads. A newer one is ignored, and the app keeps its current list. */
internal const val SUPPORTED_FEED_VERSION = 1

/**
 * The site's feed: the web apps opted in to Bachelor Party Box, grouped by the section the site
 * puts them in (`showIn: { 'bachelor-party-box': 'games' }` on the site). Text comes per language
 * code (`en`, `pt`).
 */
@Serializable
internal data class RemoteCatalogDto(
    val version: Int,
    val sections: List<RemoteSectionDto>,
)

@Serializable
internal data class RemoteSectionDto(
    val id: String,
    val games: List<RemoteGameDto>,
)

@Serializable
internal data class RemoteGameDto(
    val id: String,
    val title: Map<String, String>,
    val description: Map<String, String>,
    val playUrl: String,
    val iconUrl: String? = null,
    val minPlayers: Int? = null,
    val maxPlayers: Int? = null,
    /** Not in feed version 1 yet: read if the site adds it, else the bundled entry's author is used. */
    val author: String? = null,
)

/** A parsed, validated feed: what the repository serves once one has been fetched. */
internal class RemoteCatalog private constructor(
    private val games: List<Pair<DigitalSection, RemoteGameDto>>,
) {
    /** The games in feed order (the site's page order); the list screen groups them by section. */
    fun games(language: AppLanguage): List<DigitalGame> =
        games.map { (section, g) ->
            DigitalGame(
                id = g.id,
                title = g.title.localized(language),
                description = g.description.localized(language),
                playUrl = g.playUrl,
                section = section,
                minPlayers = g.minPlayers,
                maxPlayers = g.maxPlayers,
                // The bundled icon of an app the app shipped with, while the remote one loads or offline.
                iconKey = g.id,
                author = g.author?.takeIf { it.isNotBlank() } ?: DigitalGameCatalog.authorOf(g.id),
                iconUrl = g.iconUrl?.takeIf { it.startsWith("https://") },
            )
        }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /**
         * The feed's section ids (the values of `showIn['bachelor-party-box']` on the site). A game in
         * any other section is left out until the app learns that section.
         */
        private val sections =
            mapOf(
                "games" to DigitalSection.GAMES,
                "helpers" to DigitalSection.HELPERS,
            )

        /**
         * Parses [raw], or returns null if it can't be used: malformed, a newer format, or no
         * playable game. Invalid games (no https link, no English title) are dropped one by one.
         */
        fun parse(raw: String): RemoteCatalog? {
            val dto = runCatching { json.decodeFromString<RemoteCatalogDto>(raw) }.getOrNull() ?: return null
            if (dto.version > SUPPORTED_FEED_VERSION) return null
            val games =
                dto.sections.flatMap { s ->
                    val section = sections[s.id] ?: return@flatMap emptyList()
                    s.games.filter { it.isValid() }.map { section to it }
                }
            return games.distinctBy { it.second.id }.takeIf { it.isNotEmpty() }?.let(::RemoteCatalog)
        }

        private fun RemoteGameDto.isValid() =
            id.isNotBlank() &&
                playUrl.startsWith("https://") &&
                !title[AppLanguage.EN.tag].isNullOrBlank() &&
                !description[AppLanguage.EN.tag].isNullOrBlank()

        /** The text in [language], falling back to English when the site has no translation. */
        private fun Map<String, String>.localized(language: AppLanguage): String =
            this[language.tag]?.takeIf { it.isNotBlank() } ?: getValue(AppLanguage.EN.tag)
    }
}
