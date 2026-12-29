package br.com.fatcatstudio.luzdafe.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.fatcatstudio.luzdafe.core.ads.UnlockProblem
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAdResult
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAds
import br.com.fatcatstudio.luzdafe.feature.dailyword.data.DailyWordRepository
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWord
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWordAccess
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWordAccessPolicy
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteKey
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteType
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoritesRepository
import br.com.fatcatstudio.luzdafe.feature.favorites.data.dailyWordKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

data class HomeUiState(
    val today: LocalDate,
    val selectedDate: LocalDate,
    val isLoading: Boolean = true,
    val dailyWord: DailyWord? = null,
    val canGoToPrevious: Boolean = false,
    val canGoToNext: Boolean = false,
    val isDailyWordFavorite: Boolean = false,
    val isPrayerFavorite: Boolean = false,
    val entitlements: Entitlements = Entitlements.Free,
    /** Dia bloqueado que o usuário tentou abrir: a UI pergunta se ele quer ver um anúncio. */
    val pendingUnlock: LocalDate? = null,
    val isWatchingAd: Boolean = false,
    val unlockProblem: UnlockProblem? = null,
    /** Dia liberado por anúncio premiado; vale só enquanto o usuário permanecer nele. */
    val unlockedByAd: LocalDate? = null,
) {
    val isToday: Boolean get() = selectedDate == today
    val isViewingUnlockedByAd: Boolean get() = unlockedByAd != null && unlockedByAd == selectedDate
}

class HomeViewModel(
    private val repository: DailyWordRepository,
    private val favorites: FavoritesRepository,
    private val accessPolicy: DailyWordAccessPolicy,
    private val entitlementStore: EntitlementStore,
    private val rewardedAds: RewardedAds,
    today: () -> LocalDate,
) : ViewModel() {

    private val content = MutableStateFlow(today().let { HomeUiState(today = it, selectedDate = it) })

    val uiState: StateFlow<HomeUiState> = combine(
        content,
        favorites.favorites,
        entitlementStore.entitlements,
    ) { state, favoriteKeys, entitlements ->
        val word = state.dailyWord
        state.copy(
            isDailyWordFavorite = word != null && dailyWordKey(word) in favoriteKeys,
            isPrayerFavorite = word != null && FavoriteKey(FavoriteType.PRAYER, word.prayer.id) in favoriteKeys,
            entitlements = entitlements,
            // Dias anteriores à janela gratuita continuam navegáveis: abrem pela oferta de anúncio.
            canGoToPrevious = state.selectedDate > accessPolicy.earliestDate(),
            canGoToNext = state.selectedDate < state.today,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), content.value)

    /** Primeiro dia do acervo (limite de navegação do calendário). */
    val archiveStart: LocalDate get() = accessPolicy.earliestDate()

    init {
        load(content.value.selectedDate)
        // Se o Premium acabar enquanto o usuário vê um dia antigo, volta para hoje.
        viewModelScope.launch {
            entitlementStore.entitlements.collect {
                if (!canView(content.value.selectedDate)) goToToday()
            }
        }
    }

    fun accessOf(date: LocalDate): DailyWordAccess =
        accessPolicy.access(date, content.value.today, entitlementStore.entitlements.value)

    fun selectDate(date: LocalDate) {
        val state = content.value
        if (date == state.selectedDate && canView(date)) return
        when (accessOf(date)) {
            DailyWordAccess.AVAILABLE -> {
                // Sair de um dia liberado por anúncio o bloqueia de novo.
                content.update { it.copy(unlockedByAd = null, pendingUnlock = null, unlockProblem = null) }
                load(date)
            }
            DailyWordAccess.LOCKED -> content.update { it.copy(pendingUnlock = date, unlockProblem = null) }
            DailyWordAccess.UNAVAILABLE -> Unit
        }
    }

    fun showPreviousDay() = selectDate(content.value.selectedDate.minus(1, DateTimeUnit.DAY))

    fun showNextDay() = selectDate(content.value.selectedDate.plus(1, DateTimeUnit.DAY))

    /** Chamado só depois de o usuário aceitar explicitamente (exigência da política de anúncios premiados). */
    fun watchAdToUnlock() {
        val date = content.value.pendingUnlock ?: return
        if (content.value.isWatchingAd) return
        content.update { it.copy(isWatchingAd = true, unlockProblem = null) }
        viewModelScope.launch {
            when (rewardedAds.show()) {
                RewardedAdResult.REWARD_EARNED -> {
                    content.update { it.copy(isWatchingAd = false, pendingUnlock = null, unlockedByAd = date) }
                    load(date)
                }
                RewardedAdResult.DISMISSED_EARLY ->
                    content.update { it.copy(isWatchingAd = false, unlockProblem = UnlockProblem.AD_NOT_COMPLETED) }
                RewardedAdResult.NOT_AVAILABLE ->
                    content.update { it.copy(isWatchingAd = false, unlockProblem = UnlockProblem.NO_AD_AVAILABLE) }
            }
        }
    }

    fun dismissUnlockOffer() {
        content.update { it.copy(pendingUnlock = null, unlockProblem = null) }
    }

    /** Usuário saiu da tela: o dia liberado por anúncio deixa de valer. */
    fun onLeaveScreen() {
        content.update { it.copy(pendingUnlock = null, unlockProblem = null) }
        if (content.value.unlockedByAd != null) goToToday()
    }

    fun toggleDailyWordFavorite() {
        content.value.dailyWord?.let { favorites.toggle(dailyWordKey(it)) }
    }

    fun togglePrayerFavorite() {
        content.value.dailyWord?.let { favorites.toggle(FavoriteKey(FavoriteType.PRAYER, it.prayer.id)) }
    }

    private fun canView(date: LocalDate): Boolean =
        accessOf(date) == DailyWordAccess.AVAILABLE || date == content.value.unlockedByAd

    private fun goToToday() {
        content.update { it.copy(unlockedByAd = null) }
        load(content.value.today)
    }

    private fun load(date: LocalDate) {
        if (date == content.value.selectedDate && content.value.dailyWord?.date == date) return
        content.update { it.copy(selectedDate = date, isLoading = true) }
        viewModelScope.launch {
            val word = repository.getDailyWord(date)
            content.update { if (it.selectedDate == date) it.copy(isLoading = false, dailyWord = word) else it }
        }
    }
}
