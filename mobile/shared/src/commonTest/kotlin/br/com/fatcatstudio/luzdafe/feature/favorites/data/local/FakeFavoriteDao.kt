package br.com.fatcatstudio.luzdafe.feature.favorites.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** DAO em memória para testes no host (o Room com SQLite empacotado roda só no aparelho). */
class FakeFavoriteDao : FavoriteDao {
    private val state = MutableStateFlow<List<FavoriteEntity>>(emptyList())
    var rows: List<FavoriteEntity>
        get() = state.value
        set(value) { state.value = value }

    override fun observeAll(): Flow<List<FavoriteEntity>> = state

    override suspend fun exists(type: String, itemId: String) = rows.any { it.type == type && it.itemId == itemId }

    override suspend fun insert(favorite: FavoriteEntity) {
        if (!exists(favorite.type, favorite.itemId)) rows = rows + favorite
    }

    override suspend fun delete(type: String, itemId: String) {
        rows = rows.filterNot { it.type == type && it.itemId == itemId }
    }

    override suspend fun deleteAll() {
        rows = emptyList()
    }
}
