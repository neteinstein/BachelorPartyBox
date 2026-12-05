package org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase

import org.neteinstein.bachelorpartybox.core.model.Category
import org.neteinstein.bachelorpartybox.core.model.FilterOptions
import org.neteinstein.bachelorpartybox.core.model.GameFilter
import org.neteinstein.bachelorpartybox.core.model.InPersonGame
import org.neteinstein.bachelorpartybox.feature.inperson.domain.InPersonGameRepository
import kotlin.random.Random

class GetCategoriesUseCase(
    private val repository: InPersonGameRepository,
) {
    suspend operator fun invoke(): List<Category> = repository.categories()
}

class GetCategoryUseCase(
    private val repository: InPersonGameRepository,
) {
    suspend operator fun invoke(id: String): Category? = repository.category(id)
}

/** Every game matching [GameFilter], in catalog order. */
class FilterGamesUseCase(
    private val repository: InPersonGameRepository,
) {
    suspend operator fun invoke(filter: GameFilter): List<InPersonGame> = repository.games().filter(filter::matches)
}

/** The filter chips that narrow the catalog at all (see [FilterOptions]). */
class GetFilterOptionsUseCase(
    private val repository: InPersonGameRepository,
) {
    suspend operator fun invoke(): FilterOptions = FilterOptions.of(repository.games())
}

class GetGameUseCase(
    private val repository: InPersonGameRepository,
) {
    suspend operator fun invoke(id: String): InPersonGame? = repository.game(id)
}

/**
 * "Surprise me": a random game that fits [GameFilter]. Avoids [excludeId] (the game on screen)
 * whenever another candidate exists. Null when nothing matches.
 */
class PickRandomGameUseCase(
    private val repository: InPersonGameRepository,
    private val random: Random = Random.Default,
) {
    suspend operator fun invoke(
        filter: GameFilter = GameFilter(),
        excludeId: String? = null,
    ): InPersonGame? {
        val candidates = repository.games().filter(filter::matches)
        val pool = candidates.filter { it.id != excludeId }.ifEmpty { candidates }
        return if (pool.isEmpty()) null else pool[random.nextInt(pool.size)]
    }
}
