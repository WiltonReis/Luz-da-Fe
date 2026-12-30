package br.com.fatcatstudio.luzdafe.feature.playlists.domain

import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer

/** Lista de orações montada pelo usuário, na ordem escolhida por ele (novas entram no fim). */
data class Playlist(
    val id: String,
    val name: String,
    val prayerIds: List<String>,
)

const val PLAYLIST_NAME_MAX_LENGTH = 40

enum class PlaylistNameProblem { BLANK, TOO_LONG }

fun validatePlaylistName(raw: String): PlaylistNameProblem? {
    val name = raw.trim()
    return when {
        name.isEmpty() -> PlaylistNameProblem.BLANK
        name.length > PLAYLIST_NAME_MAX_LENGTH -> PlaylistNameProblem.TOO_LONG
        else -> null
    }
}

/**
 * A lista com o item de [from] levado para [to] (os demais deslizam).
 * Índice fora da lista ou posição igual devolvem a lista como está.
 */
fun <T> List<T>.moved(from: Int, to: Int): List<T> {
    if (from == to || from !in indices || to !in indices) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}

/** Onde fica o item que estava em [index] depois de o item de [from] ir para [to]. */
fun positionAfterMove(index: Int, from: Int, to: Int): Int = when {
    index == from -> to
    from < index && index <= to -> index - 1
    to <= index && index < from -> index + 1
    else -> index
}

/** Item da leitura em sequência: oração ou espaço de anúncio (plano gratuito). */
sealed interface ReadingItem {
    data class PrayerItem(val prayer: Prayer, val position: Int) : ReadingItem
    data class Ad(val key: String) : ReadingItem
}

/**
 * Monta a leitura da playlist inteira. No plano gratuito entra um banner a cada [adEvery] orações,
 * nunca depois da última (não termina a leitura com anúncio).
 */
fun buildReadingSequence(prayers: List<Prayer>, showAds: Boolean, adEvery: Int = 2): List<ReadingItem> = buildList {
    prayers.forEachIndexed { index, prayer ->
        add(ReadingItem.PrayerItem(prayer, index + 1))
        val isLast = index == prayers.lastIndex
        if (showAds && !isLast && (index + 1) % adEvery == 0) add(ReadingItem.Ad("ad-after-$index"))
    }
}
