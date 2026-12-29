package br.com.fatcatstudio.luzdafe.feature.playlists.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import br.com.fatcatstudio.luzdafe.core.designsystem.DragHandleIcon
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.moved
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer
import br.com.fatcatstudio.luzdafe.resources.playlist_move_down
import br.com.fatcatstudio.luzdafe.resources.playlist_move_up
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.fatcatstudio.luzdafe.app.AppContainer
import br.com.fatcatstudio.luzdafe.core.designsystem.AdBannerPlaceholder
import br.com.fatcatstudio.luzdafe.core.designsystem.LoadingBox
import br.com.fatcatstudio.luzdafe.core.designsystem.NarrationPlayerBar
import br.com.fatcatstudio.luzdafe.core.designsystem.PalavraTopBar
import br.com.fatcatstudio.luzdafe.core.designsystem.PlaylistAddIcon
import br.com.fatcatstudio.luzdafe.core.designsystem.ScriptureTextStyle
import br.com.fatcatstudio.luzdafe.core.designsystem.SectionLabel
import br.com.fatcatstudio.luzdafe.core.narration.NarrationAccess
import br.com.fatcatstudio.luzdafe.feature.playlists.data.PlaylistRepository
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.Playlist
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.ReadingItem
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.readingMinutes
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.dialog_cancel
import br.com.fatcatstudio.luzdafe.resources.playlist_count_many
import br.com.fatcatstudio.luzdafe.resources.playlist_count_many_short
import br.com.fatcatstudio.luzdafe.resources.playlist_count_none
import br.com.fatcatstudio.luzdafe.resources.playlist_count_one
import br.com.fatcatstudio.luzdafe.resources.playlist_count_one_short
import br.com.fatcatstudio.luzdafe.resources.playlist_delete
import br.com.fatcatstudio.luzdafe.resources.playlist_delete_body
import br.com.fatcatstudio.luzdafe.resources.playlist_delete_title
import br.com.fatcatstudio.luzdafe.resources.playlist_empty
import br.com.fatcatstudio.luzdafe.resources.playlist_listen
import br.com.fatcatstudio.luzdafe.resources.playlist_listen_premium_hint
import br.com.fatcatstudio.luzdafe.resources.playlist_new
import br.com.fatcatstudio.luzdafe.resources.playlist_next
import br.com.fatcatstudio.luzdafe.resources.playlist_not_found
import br.com.fatcatstudio.luzdafe.resources.playlist_now_playing
import br.com.fatcatstudio.luzdafe.resources.playlist_previous
import br.com.fatcatstudio.luzdafe.resources.playlist_read
import br.com.fatcatstudio.luzdafe.resources.playlist_remove_prayer
import br.com.fatcatstudio.luzdafe.resources.playlists_empty_body
import br.com.fatcatstudio.luzdafe.resources.playlists_empty_title
import br.com.fatcatstudio.luzdafe.resources.prayer_reading_time
import br.com.fatcatstudio.luzdafe.resources.reading_position
import org.jetbrains.compose.resources.stringResource

@Composable
fun playlistCountLabel(count: Int, minutes: Int?): String = when {
    count == 0 -> stringResource(Res.string.playlist_count_none)
    minutes == null && count == 1 -> stringResource(Res.string.playlist_count_one_short)
    minutes == null -> stringResource(Res.string.playlist_count_many_short, count)
    count == 1 -> stringResource(Res.string.playlist_count_one, minutes)
    else -> stringResource(Res.string.playlist_count_many, count, minutes)
}

/** Aba "Playlists" dentro de Favoritos. */
@Composable
fun PlaylistsTab(repository: PlaylistRepository, onOpenPlaylist: (String) -> Unit) {
    val playlists by repository.playlists.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedButton(onClick = { creating = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text(stringResource(Res.string.playlist_new), Modifier.padding(start = 8.dp))
            }
        }
        if (playlists.isEmpty()) {
            item { EmptyPlaylists() }
        }
        items(playlists, key = { it.id }) { playlist ->
            PlaylistCard(playlist, onClick = { onOpenPlaylist(playlist.id) })
        }
    }

    if (creating) {
        NewPlaylistDialog(
            onCreate = { name ->
                repository.create(name)
                creating = false
            },
            onDismiss = { creating = false },
        )
    }
}

@Composable
private fun PlaylistCard(playlist: Playlist, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                Modifier.size(48.dp).padding(0.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(PlaylistAddIcon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(playlist.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    playlistCountLabel(playlist.prayerIds.size, minutes = null),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun EmptyPlaylists() {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 40.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(PlaylistAddIcon, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(48.dp))
        Text(stringResource(Res.string.playlists_empty_title), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(Res.string.playlists_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun PlaylistRoute(
    container: AppContainer,
    playlistId: String,
    onBack: () -> Unit,
    onOpenPrayer: (String) -> Unit,
    onRead: () -> Unit,
    onOpenPlans: () -> Unit,
) {
    val viewModel = viewModel(key = "playlist-$playlistId") {
        PlaylistViewModel(playlistId, container.playlistRepository, container.prayerRepository, container.entitlementStore)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val narration by viewModel.narration.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }

    // Durante o arrasto a ordem vive aqui; ao soltar vai uma única movePrayer para o ViewModel.
    // Fica até a lista nova chegar do ViewModel, para não piscar a ordem antiga.
    var dragOrder by remember { mutableStateOf<List<Prayer>?>(null) }
    LaunchedEffect(state.prayers) { dragOrder = null }
    val prayers = dragOrder ?: state.prayers
    val listState = rememberLazyListState()
    val reorder = rememberDragToReorderState(
        listState = listState,
        onMove = { fromKey, toKey ->
            val current = dragOrder ?: state.prayers
            val from = current.indexOfFirst { it.id == fromKey }
            val to = current.indexOfFirst { it.id == toKey }
            if (from < 0 || to < 0) {
                false
            } else {
                dragOrder = current.moved(from, to)
                true
            }
        },
        onDragEnd = { key ->
            val from = state.prayers.indexOfFirst { it.id == key }
            val to = dragOrder?.indexOfFirst { it.id == key } ?: from
            if (from < 0 || from == to) dragOrder = null else viewModel.movePrayer(from, to)
        },
    )

    DisposableEffect(viewModel) {
        onDispose { viewModel.onLeaveScreen() }
    }

    val playlist = state.playlist
    Column(Modifier.fillMaxSize()) {
        PalavraTopBar(
            title = playlist?.name.orEmpty(),
            onBack = onBack,
            actions = {
                if (playlist != null) {
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(Res.string.playlist_delete))
                    }
                }
            },
        )
        when {
            state.isLoading -> LoadingBox()
            playlist == null -> Text(stringResource(Res.string.playlist_not_found), Modifier.padding(20.dp))
            else -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        playlistCountLabel(state.prayers.size, state.totalMinutes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
                if (state.prayers.isNotEmpty()) {
                    item {
                        PlaylistActions(
                            premiumRequired = narration.access == NarrationAccess.PREMIUM_REQUIRED,
                            onListen = if (narration.access == NarrationAccess.PREMIUM_REQUIRED) onOpenPlans else viewModel::playAll,
                            onRead = onRead,
                        )
                    }
                }
                val current = state.currentPrayer
                if (state.isQueueActive && current != null) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            NarrationPlayerBar(
                                title = "${stringResource(Res.string.playlist_now_playing, (state.currentIndex ?: 0) + 1, state.prayers.size)} · ${current.title}",
                                state = narration,
                                onTogglePlay = viewModel::togglePlay,
                                onCycleSpeed = viewModel::cycleSpeed,
                                onPremiumRequired = onOpenPlans,
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                IconButton(onClick = viewModel::previous, enabled = (state.currentIndex ?: 0) > 0) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(Res.string.playlist_previous))
                                }
                                IconButton(onClick = viewModel::next, enabled = (state.currentIndex ?: 0) < state.prayers.lastIndex) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(Res.string.playlist_next))
                                }
                            }
                        }
                    }
                }
                if (state.prayers.isEmpty()) {
                    item {
                        Text(
                            stringResource(Res.string.playlist_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
                itemsIndexed(prayers, key = { _, prayer -> prayer.id }) { index, prayer ->
                    PlaylistPrayerRow(
                        position = index + 1,
                        prayer = prayer,
                        isCurrent = state.isQueueActive && prayer.id == state.currentPrayer?.id,
                        reorder = reorder,
                        onClick = { onOpenPrayer(prayer.id) },
                        onRemove = { viewModel.removePrayer(prayer.id) },
                        onMoveUp = if (index > 0) ({ viewModel.movePrayer(index, index - 1) }) else null,
                        onMoveDown = if (index < prayers.lastIndex) ({ viewModel.movePrayer(index, index + 1) }) else null,
                    )
                }
            }
        }
    }

    if (confirmDelete && playlist != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(Res.string.playlist_delete_title)) },
            text = { Text(stringResource(Res.string.playlist_delete_body, playlist.name)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.deletePlaylist()
                    onBack()
                }) {
                    Text(stringResource(Res.string.playlist_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.dialog_cancel)) } },
        )
    }
}

/** Oração da playlist: arraste pela alça (ou toque e segure o card) para mudar a ordem. */
@Composable
private fun LazyItemScope.PlaylistPrayerRow(
    position: Int,
    prayer: Prayer,
    isCurrent: Boolean,
    reorder: DragToReorderState,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?,
) {
    val lifted = reorder.isLifted(prayer.id)
    val moveUpLabel = stringResource(Res.string.playlist_move_up)
    val moveDownLabel = stringResource(Res.string.playlist_move_down)
    Card(
        modifier = Modifier
            .animateItem(placementSpec = if (lifted) null else spring(visibilityThreshold = IntOffset.VisibilityThreshold))
            .zIndex(if (lifted) 1f else 0f)
            .graphicsLayer {
                translationY = reorder.translationOf(prayer.id)
                shadowElevation = if (lifted) 8.dp.toPx() else 0f
                shape = RoundedCornerShape(16.dp)
            }
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .dragToReorder(reorder, prayer.id, afterLongPress = true)
            // Quem não arrasta (leitor de tela) reordena pelas ações de acessibilidade.
            .semantics {
                customActions = listOfNotNull(
                    onMoveUp?.let { move -> CustomAccessibilityAction(moveUpLabel) { move(); true } },
                    onMoveDown?.let { move -> CustomAccessibilityAction(moveDownLabel) { move(); true } },
                )
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isCurrent -> MaterialTheme.colorScheme.primaryContainer
                lifted -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
    ) {
        Row(Modifier.padding(top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).dragToReorder(reorder, prayer.id, afterLongPress = false),
                contentAlignment = Alignment.Center,
            ) {
                Icon(DragHandleIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                "$position",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 16.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(prayer.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(Res.string.prayer_reading_time, prayer.readingMinutes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(Res.string.playlist_remove_prayer))
            }
        }
    }
}

@Composable
private fun PlaylistActions(premiumRequired: Boolean, onListen: () -> Unit, onRead: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onListen, modifier = Modifier.weight(1f)) {
                Icon(if (premiumRequired) Icons.Filled.Lock else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(stringResource(Res.string.playlist_listen), Modifier.padding(start = 8.dp))
            }
            OutlinedButton(onClick = onRead, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Text(stringResource(Res.string.playlist_read))
            }
        }
        if (premiumRequired) {
            Text(
                stringResource(Res.string.playlist_listen_premium_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

/** Leitura da playlist inteira em uma página. Plano gratuito: banner a cada 2 orações. */
@Composable
fun PlaylistReadingRoute(container: AppContainer, playlistId: String, onBack: () -> Unit, onOpenPlans: () -> Unit) {
    val viewModel = viewModel(key = "playlist-read-$playlistId") {
        PlaylistViewModel(playlistId, container.playlistRepository, container.prayerRepository, container.entitlementStore)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        PalavraTopBar(title = state.playlist?.name.orEmpty(), onBack = onBack)
        if (state.isLoading) {
            LoadingBox()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.readingSequence, key = { item ->
                    when (item) {
                        is ReadingItem.PrayerItem -> item.prayer.id
                        is ReadingItem.Ad -> item.key
                    }
                }) { item ->
                    when (item) {
                        is ReadingItem.PrayerItem -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionLabel(stringResource(Res.string.reading_position, item.position, state.prayers.size))
                            Text(item.prayer.title, style = MaterialTheme.typography.headlineSmall)
                            item.prayer.source?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(item.prayer.body, style = ScriptureTextStyle)
                            if (item.position < state.prayers.size) {
                                HorizontalDivider(Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                        is ReadingItem.Ad -> AdBannerPlaceholder(onRemoveAds = onOpenPlans)
                    }
                }
            }
        }
    }
}
