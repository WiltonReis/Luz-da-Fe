package com.palavradodia.feature.dailyword.data

import com.palavradodia.feature.dailyword.domain.DailyWord
import kotlinx.datetime.LocalDate

/** Hoje: dados de exemplo (protótipo). Depois: API `/api/v1/daily-words/{date}` com cache local. */
interface DailyWordRepository {
    suspend fun getDailyWord(date: LocalDate): DailyWord?
}
