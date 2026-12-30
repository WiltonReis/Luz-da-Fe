package br.com.fatcatstudio.luzdafe.core.designsystem

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.playlist_add
import org.jetbrains.compose.resources.stringResource

/**
 * Três barras empilhadas com "+" (traçado do ícone "playlist_add" do Material Symbols, Apache 2.0).
 * O conjunto core de ícones do Compose não o inclui.
 */
val PlaylistAddIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "PlaylistAdd",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = addPathNodes("M14,10H3v2h11V10zM14,6H3v2h11V6zM18,14v-4h-2v4h-4v2h4v4h2v-4h4v-2H18zM3,16h7v-2H3V16z"),
        fill = SolidColor(Color.Black),
    ).build()
}

@Composable
fun AddToPlaylistButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(PlaylistAddIcon, contentDescription = stringResource(Res.string.playlist_add))
    }
}

/** Duas barras horizontais (traçado do ícone "drag_handle" do Material Symbols, Apache 2.0). */
val DragHandleIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "DragHandle",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = addPathNodes("M20,9H4v2h16V9zM4,15h16v-2H4V15z"),
        fill = SolidColor(Color.Black),
    ).build()
}

/** Cruz simples (mesmo desenho do ícone da notificação do lembrete). */
val CrossIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Cross",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = addPathNodes("M11,2h2v6h6v2h-6v12h-2v-12h-6v-2h6z"),
        fill = SolidColor(Color.Black),
    ).build()
}
