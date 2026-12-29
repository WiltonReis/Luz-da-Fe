package br.com.fatcatstudio.luzdafe.feature.dailyword.data

import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWord
import kotlinx.datetime.LocalDate

/** Hoje: dados de exemplo (protótipo). Depois: API `/api/v1/daily-words/{date}` com cache local. */
interface DailyWordRepository {
    suspend fun getDailyWord(date: LocalDate): DailyWord?
}
