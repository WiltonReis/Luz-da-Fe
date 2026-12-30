package br.com.fatcatstudio.luzdafe.feature.favorites.data

import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class FavoriteType { PRAYER, DAILY_WORD }

data class FavoriteKey(val type: FavoriteType, val id: String)

/** A Palavra do Dia é identificada pela data de publicação (única por dia). */
fun dailyWordKey(dailyWord: DailyWord) = FavoriteKey(FavoriteType.DAILY_WORD, dailyWord.date.toString())

/** Hoje: em memória (protótipo). Depois: cache local + sincronização em `/api/v1/users/me/favorites`. */
interface FavoritesRepository {
    val favorites: StateFlow<Set<FavoriteKey>>
    fun toggle(key: FavoriteKey)

    /** Apaga todos (exclusão de conta). */
    fun clear()
}

class InMemoryFavoritesRepository(initial: Set<FavoriteKey> = emptySet()) : FavoritesRepository {
    private val state = MutableStateFlow(initial)
    override val favorites: StateFlow<Set<FavoriteKey>> = state.asStateFlow()

    override fun toggle(key: FavoriteKey) {
        state.update { current -> if (key in current) current - key else current + key }
    }

    override fun clear() {
        state.value = emptySet()
    }
}
