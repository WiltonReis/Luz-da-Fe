package br.com.fatcatstudio.luzdafe.feature.favorites.data.local

import br.com.fatcatstudio.luzdafe.core.database.SerialWriter
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteKey
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteType
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoritesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Clock

/** Favoritos gravados no aparelho. Depois: também sincronizados em `/api/v1/users/me/favorites`. */
class LocalFavoritesRepository(
    private val dao: FavoriteDao,
    scope: CoroutineScope,
    private val clock: Clock,
) : FavoritesRepository {

    private val writer = SerialWriter(scope)

    override val favorites: StateFlow<Set<FavoriteKey>> = dao.observeAll()
        .map { rows -> rows.mapNotNullTo(mutableSetOf()) { it.toKey() } }
        .stateIn(scope, SharingStarted.Eagerly, emptySet())

    override fun toggle(key: FavoriteKey) = writer.enqueue {
        if (dao.exists(key.type.name, key.id)) {
            dao.delete(key.type.name, key.id)
        } else {
            dao.insert(FavoriteEntity(key.type.name, key.id, clock.now().toEpochMilliseconds()))
        }
    }

    override fun clear() = writer.enqueue { dao.deleteAll() }

    /** Tipo desconhecido (gravado por uma versão mais nova do app) é ignorado, não derruba a lista. */
    private fun FavoriteEntity.toKey(): FavoriteKey? =
        FavoriteType.entries.firstOrNull { it.name == type }?.let { FavoriteKey(it, itemId) }
}
