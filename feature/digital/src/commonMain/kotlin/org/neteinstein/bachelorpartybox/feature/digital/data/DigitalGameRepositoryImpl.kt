package org.neteinstein.bachelorpartybox.feature.digital.data

import org.neteinstein.bachelorpartybox.core.model.DigitalGame
import org.neteinstein.bachelorpartybox.core.model.LanguageProvider
import org.neteinstein.bachelorpartybox.feature.digital.domain.DigitalGameRepository

class DigitalGameRepositoryImpl(
    private val languageProvider: LanguageProvider,
) : DigitalGameRepository {
    override suspend fun games(): List<DigitalGame> = DigitalGameCatalog.games(languageProvider.current())

    override suspend fun game(id: String): DigitalGame? = games().firstOrNull { it.id == id }
}
