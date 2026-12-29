package br.com.fatcatstudio.luzdafe.feature.prayer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.narration.NarrationController
import br.com.fatcatstudio.luzdafe.core.narration.NarrationState
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAds
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteKey
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteType
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoritesRepository
import br.com.fatcatstudio.luzdafe.feature.prayer.data.PrayerRepository
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCollection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrayersUiState(
    val collection: PrayerCollection = PrayerCollection.EVERYDAY,
    val selectedCategory: PrayerCategory? = null,
    val isLoading: Boolean = true,
    val prayers: List<Prayer> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
)

class PrayersViewModel(
    private val repository: PrayerRepository,
    private val favorites: FavoritesRepository,
) : ViewModel() {

    private val content = MutableStateFlow(PrayersUiState())

    val uiState: StateFlow<PrayersUiState> = combine(content, favorites.favorites) { state, keys ->
        state.copy(favoriteIds = keys.filter { it.type == FavoriteType.PRAYER }.map { it.id }.toSet())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), content.value)

    init {
        reload()
    }

    fun selectCollection(collection: PrayerCollection) {
        content.update { it.copy(collection = collection, selectedCategory = null) }
        reload()
    }

    fun selectCategory(category: PrayerCategory?) {
        content.update { it.copy(selectedCategory = category) }
        reload()
    }

    fun toggleFavorite(prayerId: String) = favorites.toggle(FavoriteKey(FavoriteType.PRAYER, prayerId))

    private fun reload() {
        val (collection, category) = content.value.let { it.collection to it.selectedCategory }
        content.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val prayers = repository.getPrayers(collection, category)
            content.update {
                if (it.collection == collection && it.selectedCategory == category) {
                    it.copy(isLoading = false, prayers = prayers)
                } else {
                    it
                }
            }
        }
    }
}

data class PrayerDetailUiState(
    val isLoading: Boolean = true,
    val prayer: Prayer? = null,
    val isFavorite: Boolean = false,
    val entitlements: Entitlements = Entitlements.Free,
)

class PrayerDetailViewModel(
    prayerId: String,
    repository: PrayerRepository,
    private val favorites: FavoritesRepository,
    entitlementStore: EntitlementStore,
    rewardedAds: RewardedAds,
) : ViewModel() {
    private val key = FavoriteKey(FavoriteType.PRAYER, prayerId)
    private val content = MutableStateFlow(PrayerDetailUiState())

    /** Narração da oração: Premium ouve direto; gratuito ouve após anúncio premiado (vale enquanto estiver aqui). */
    private val narration = NarrationController(viewModelScope, entitlementStore, rewardedAds)
    val narrationState: StateFlow<NarrationState> = narration.state

    val uiState: StateFlow<PrayerDetailUiState> = combine(
        content,
        favorites.favorites,
        entitlementStore.entitlements,
    ) { state, keys, entitlements ->
        state.copy(isFavorite = key in keys, entitlements = entitlements)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), content.value)

    init {
        viewModelScope.launch {
            val prayer = repository.getPrayer(prayerId)
            content.update { it.copy(isLoading = false, prayer = prayer) }
            prayer?.let { narration.setText("${it.title}. ${it.body}") }
        }
    }

    fun toggleFavorite() = favorites.toggle(key)

    fun togglePlay() = narration.togglePlay()

    fun watchAdToListen() = narration.watchAdToListen()

    fun dismissListenOffer() = narration.dismissOffer()

    fun cycleSpeed() = narration.cycleSpeed()

    fun onLeaveScreen() = narration.release()
}
