package br.com.fatcatstudio.luzdafe.feature.playlists.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.fatcatstudio.luzdafe.feature.playlists.data.PlaylistRepository
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.PLAYLIST_NAME_MAX_LENGTH
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.PlaylistNameProblem
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.validatePlaylistName
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.dialog_cancel
import br.com.fatcatstudio.luzdafe.resources.playlist_create
import br.com.fatcatstudio.luzdafe.resources.playlist_name_blank
import br.com.fatcatstudio.luzdafe.resources.playlist_name_label
import br.com.fatcatstudio.luzdafe.resources.playlist_name_too_long
import br.com.fatcatstudio.luzdafe.resources.playlist_new
import br.com.fatcatstudio.luzdafe.resources.playlist_sheet_empty
import br.com.fatcatstudio.luzdafe.resources.playlist_sheet_title
import org.jetbrains.compose.resources.stringResource

/** Painel "Salvar em playlist": marca/desmarca a oração em cada playlist e cria novas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistSheet(prayerId: String, repository: PlaylistRepository, onDismiss: () -> Unit) {
    val playlists by repository.playlists.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                stringResource(Res.string.playlist_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            )
            if (playlists.isEmpty()) {
                Text(
                    stringResource(Res.string.playlist_sheet_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp),
                )
            }
            playlists.forEach { playlist ->
                val checked = prayerId in playlist.prayerIds
                val toggle = {
                    if (checked) repository.removePrayer(playlist.id, prayerId) else repository.addPrayer(playlist.id, prayerId)
                }
                Row(
                    Modifier.fillMaxWidth().clickable(onClick = toggle).padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = checked, onCheckedChange = { toggle() })
                    Column(Modifier.weight(1f)) {
                        Text(playlist.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            playlistCountLabel(playlist.prayerIds.size, minutes = null),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            TextButton(onClick = { creating = true }) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text(stringResource(Res.string.playlist_new), Modifier.padding(start = 8.dp))
            }
        }
    }

    if (creating) {
        NewPlaylistDialog(
            onCreate = { name ->
                val playlist = repository.create(name)
                repository.addPrayer(playlist.id, prayerId)
                creating = false
            },
            onDismiss = { creating = false },
        )
    }
}

@Composable
fun NewPlaylistDialog(onCreate: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var showProblem by remember { mutableStateOf(false) }
    val problem = validatePlaylistName(name)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.playlist_new)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(Res.string.playlist_name_label)) },
                singleLine = true,
                isError = showProblem && problem != null,
                supportingText = {
                    if (showProblem && problem != null) {
                        Text(
                            when (problem) {
                                PlaylistNameProblem.BLANK -> stringResource(Res.string.playlist_name_blank)
                                PlaylistNameProblem.TOO_LONG -> stringResource(Res.string.playlist_name_too_long, PLAYLIST_NAME_MAX_LENGTH)
                            },
                        )
                    }
                },
            )
        },
        confirmButton = {
            TextButton(onClick = { if (problem == null) onCreate(name) else showProblem = true }) {
                Text(stringResource(Res.string.playlist_create))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.dialog_cancel)) } },
    )
}
