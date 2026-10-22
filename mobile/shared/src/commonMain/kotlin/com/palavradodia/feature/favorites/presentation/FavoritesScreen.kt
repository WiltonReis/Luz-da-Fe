package com.palavradodia.feature.favorites.presentation

import androidx.compose.foundation.layout.Arrangement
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
import com.palavradodia.app.AppContainer
import com.palavradodia.core.designsystem.PalavraTopBar
import com.palavradodia.core.designsystem.SectionCard
import com.palavradodia.core.designsystem.SectionLabel
import com.palavradodia.core.designsystem.formatLongDate
import com.palavradodia.core.session.SessionStore
import com.palavradodia.core.session.UserSession
import com.palavradodia.feature.dailyword.data.DailyWordRepository
import com.palavradodia.feature.dailyword.domain.DailyWord
import com.palavradodia.feature.favorites.data.FavoriteType
import com.palavradodia.feature.favorites.data.FavoritesRepository
import com.palavradodia.feature.prayer.data.PrayerRepository
import com.palavradodia.feature.prayer.domain.Prayer
import com.palavradodia.feature.prayer.presentation.PrayerCard
import com.palavradodia.resources.Res
import com.palavradodia.resources.favorites_empty_body
import com.palavradodia.resources.favorites_empty_title
import com.palavradodia.resources.favorites_section_daily_words
import com.palavradodia.resources.favorites_section_prayers
import com.palavradodia.resources.favorites_sync_hint
import com.palavradodia.resources.favorites_title
import com.palavradodia.resources.profile_sign_in_google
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
    favorites: FavoritesRepository,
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
}

@Composable
fun FavoritesRoute(
    container: AppContainer,
    onOpenPrayer: (String) -> Unit,
    onSignIn: () -> Unit,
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
    FavoritesScreen(state, onOpenPrayer, onSignIn)
}

@Composable
fun FavoritesScreen(
    state: FavoritesUiState,
    onOpenPrayer: (String) -> Unit,
    onSignIn: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        PalavraTopBar(stringResource(Res.string.favorites_title))
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        Text(formatLongDate(word.date), style = MaterialTheme.typography.labelMedium)
                        Text(word.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${word.passage.reference.label} (${word.passage.translationCode})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            if (state.prayers.isNotEmpty()) {
                item { SectionLabel(stringResource(Res.string.favorites_section_prayers)) }
                items(state.prayers, key = { it.id }) { prayer -> PrayerCard(prayer, onClick = { onOpenPrayer(prayer.id) }) }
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
