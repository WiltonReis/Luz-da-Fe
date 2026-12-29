package br.com.fatcatstudio.luzdafe.feature.dailyword.domain

import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer
import kotlinx.datetime.LocalDate

data class DailyWord(
    val id: String,
    val date: LocalDate,
    val title: String,
    val passage: Passage,
    val reflection: String,
    val prayer: Prayer,
)

data class Passage(
    val reference: PassageReference,
    val text: String,
    /** Sigla da tradução, exibida junto ao trecho por exigência de atribuição (ex.: BLIVRE). */
    val translationCode: String,
)

data class PassageReference(
    val bookName: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int = verseStart,
) {
    init {
        require(chapter > 0 && verseStart > 0 && verseEnd >= verseStart) { "Invalid passage reference" }
    }

    val label: String
        get() = if (verseStart == verseEnd) {
            "$bookName $chapter:$verseStart"
        } else {
            "$bookName $chapter:$verseStart-$verseEnd"
        }
}
