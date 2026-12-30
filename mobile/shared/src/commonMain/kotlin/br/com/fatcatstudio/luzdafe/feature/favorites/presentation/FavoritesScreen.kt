package br.com.fatcatstudio.luzdafe.feature.favorites.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import br.com.fatcatstudio.luzdafe.core.designsystem.FavoriteButton
import br.com.fatcatstudio.luzdafe.feature.playlists.presentation.PlaylistsTab
import br.com.fatcatstudio.luzdafe.resources.favorites_tab_favorites
import br.com.fatcatstudio.luzdafe.resources.favorites_tab_playlists
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.fatcatstudio.luzdafe.app.AppContainer
import br.com.fatcatstudio.luzdafe.core.designsystem.PalavraTopBar
import br.com.fatcatstudio.luzdafe.core.designsystem.SectionCard
import br.com.fatcatstudio.luzdafe.core.designsystem.SectionLabel
import br.com.fatcatstudio.luzdafe.core.designsystem.formatLongDate
import br.com.fatcatstudio.luzdafe.core.session.SessionStore
import br.com.fatcatstudio.luzdafe.core.session.UserSession
import br.com.fatcatstudio.luzdafe.feature.dailyword.data.DailyWordRepository
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWord
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteKey
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteType
import br.com.fatcatstudio.luzdafe.feature.favorites.data.dailyWordKey
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoritesRepository
import br.com.fatcatstudio.luzdafe.feature.prayer.data.PrayerRepository
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer
import br.com.fatcatstudio.luzdafe.feature.prayer.presentation.PrayerCard
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.favorites_empty_body
import br.com.fatcatstudio.luzdafe.resources.favorites_empty_title
import br.com.fatcatstudio.luzdafe.resources.favorites_section_daily_words
import br.com.fatcatstudio.luzdafe.resources.favorites_section_prayers
import br.com.fatcatstudio.luzdafe.resources.favorites_sync_hint
import br.com.fatcatstudio.luzdafe.resources.favorites_title
import br.com.fatcatstudio.luzdafe.resources.profile_sign_in_google
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

data class FavoritesUiState(
    val dailyWords: List<DailyWord> = emptyList(),
    val prayers: List<Prayer> = emptyList(),
    val session: UserSession? = null,
) {
    val isEmpty: Boolean get() = dailyWords.isEmpty() && prayers.isEmpty()
}

class FavoritesViewModel(
    private val favorites: FavoritesRepository,
    prayerRepository: PrayerRepository,
    dailyWordRepository: DailyWordRepository,
    sessionStore: SessionStore,
) : ViewModel() {
    val uiState: StateFlow<FavoritesUiState> = combine(favorites.favorites, sessionStore.session) { keys, session ->
        FavoritesUiState(
            dailyWords = keys.filter { it.type == FavoriteType.DAILY_WORD }
                .mapNotNull { key -> dailyWordRepository.getDailyWord(LocalDate.parse(key.id)) }
                .sortedByDescending { it.date },
            prayers = keys.filter { it.type == FavoriteType.PRAYER }.mapNotNull { prayerRepository.getPrayer(it.id) },
            session = session,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    /** Desmarcar o coração em Favoritos tira o item da lista. */
    fun unfavoritePrayer(prayerId: String) = favorites.toggle(FavoriteKey(FavoriteType.PRAYER, prayerId))

    fun unfavoriteDailyWord(dailyWord: DailyWord) = favorites.toggle(dailyWordKey(dailyWord))
}

@Composable
fun FavoritesRoute(
    container: AppContainer,
    onOpenPrayer: (String) -> Unit,
    onSignIn: () -> Unit,
    onAddToPlaylist: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit,
) {
    val viewModel = viewModel {
        FavoritesViewModel(
            container.favoritesRepository,
            container.prayerRepository,
            container.dailyWordRepository,
            container.sessionStore,
        )
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        PalavraTopBar(stringResource(Res.string.favorites_title))
        PrimaryTabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.background) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(Res.string.favorites_tab_favorites)) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(Res.string.favorites_tab_playlists)) })
        }
        if (tab == 0) {
            FavoritesList(
                state = state,
                onOpenPrayer = onOpenPrayer,
                onSignIn = onSignIn,
                onUnfavoritePrayer = viewModel::unfavoritePrayer,
                onUnfavoriteDailyWord = viewModel::unfavoriteDailyWord,
                onAddToPlaylist = onAddToPlaylist,
            )
        } else {
            PlaylistsTab(container.playlistRepository, onOpenPlaylist)
        }
    }
}

@Composable
fun FavoritesList(
    state: FavoritesUiState,
    onOpenPrayer: (String) -> Unit,
    onSignIn: () -> Unit,
    onUnfavoritePrayer: (String) -> Unit,
    onUnfavoriteDailyWord: (DailyWord) -> Unit,
    onAddToPlaylist: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.session == null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(stringResource(Res.string.favorites_sync_hint), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = onSignIn, modifier = Modifier.align(Alignment.End)) {
                            Text(stringResource(Res.string.profile_sign_in_google))
                        }
                    }
                }
            }
        }
        if (state.isEmpty) {
            item { EmptyFavorites() }
        }
        if (state.dailyWords.isNotEmpty()) {
            item { SectionLabel(stringResource(Res.string.favorites_section_daily_words)) }
            items(state.dailyWords, key = { it.id }) { word ->
                SectionCard(Modifier) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(formatLongDate(word.date), style = MaterialTheme.typography.labelMedium)
                            Text(word.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${word.passage.reference.label} (${word.passage.translationCode})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        FavoriteButton(isFavorite = true, onToggle = { onUnfavoriteDailyWord(word) })
                    }
                }
            }
        }
        if (state.prayers.isNotEmpty()) {
            item { SectionLabel(stringResource(Res.string.favorites_section_prayers)) }
            items(state.prayers, key = { it.id }) { prayer ->
                PrayerCard(
                    prayer = prayer,
                    onClick = { onOpenPrayer(prayer.id) },
                    isFavorite = true,
                    onToggleFavorite = { onUnfavoritePrayer(prayer.id) },
                    onAddToPlaylist = { onAddToPlaylist(prayer.id) },
                )
            }
        }
    }
}

@Composable
private fun EmptyFavorites() {
    Box(Modifier.padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(
                Icons.Filled.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.outline,
            )
            Text(stringResource(Res.string.favorites_empty_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(Res.string.favorites_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
