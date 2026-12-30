package br.com.fatcatstudio.luzdafe.feature.dailyword.domain

import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.entitlement.Feature
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

enum class DailyWordAccess {
    AVAILABLE,

    /** Existe, mas o plano gratuito só abre assistindo a um anúncio premiado (vale por visita) ou assinando. */
    LOCKED,

    /** Futuro (D-007) ou anterior ao início do acervo. */
    UNAVAILABLE,
}

/**
 * Quais Palavras do Dia o usuário pode abrir (decisão do dono do produto, 2026-10-22):
 * - plano gratuito: hoje e os dias anteriores até completar [freeDaysIncludingToday];
 *   dias mais antigos ficam [DailyWordAccess.LOCKED] (abrem com anúncio premiado, uma visita por anúncio);
 * - Premium ([Feature.FULL_ARCHIVE]): todo o acervo desde [archiveStart];
 * - ninguém vê datas futuras.
 *
 * O backend aplica a mesma regra em `GET /api/v1/daily-words/{date}` — o app não é a fonte da verdade.
 */
class DailyWordAccessPolicy(
    private val freeDaysIncludingToday: Int,
    private val archiveStart: LocalDate,
) {
    init {
        require(freeDaysIncludingToday > 0) { "freeDaysIncludingToday must be positive" }
    }

    fun access(date: LocalDate, today: LocalDate, entitlements: Entitlements): DailyWordAccess = when {
        date > today || date < archiveStart -> DailyWordAccess.UNAVAILABLE
        date >= firstFreeDate(today) || entitlements.has(Feature.FULL_ARCHIVE) -> DailyWordAccess.AVAILABLE
        else -> DailyWordAccess.LOCKED
    }

    fun earliestAccessibleDate(today: LocalDate, entitlements: Entitlements): LocalDate =
        if (entitlements.has(Feature.FULL_ARCHIVE)) archiveStart else firstFreeDate(today)

    fun earliestDate(): LocalDate = archiveStart

    private fun firstFreeDate(today: LocalDate): LocalDate =
        maxOf(today.minus(freeDaysIncludingToday - 1, DateTimeUnit.DAY), archiveStart)
}
