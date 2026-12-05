package org.neteinstein.bachelorpartybox.feature.inperson.domain

import org.neteinstein.bachelorpartybox.core.model.Category
import org.neteinstein.bachelorpartybox.core.model.InPersonGame

/** The game catalog in the app language. */
interface InPersonGameRepository {
    suspend fun categories(): List<Category>

    suspend fun games(): List<InPersonGame>

    suspend fun game(id: String): InPersonGame?

    suspend fun category(id: String): Category?
}
