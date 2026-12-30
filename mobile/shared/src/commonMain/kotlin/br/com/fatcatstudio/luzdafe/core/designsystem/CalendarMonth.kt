package br.com.fatcatstudio.luzdafe.core.designsystem

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/**
 * Grade de um mês para o calendário, com semanas começando no domingo (padrão brasileiro).
 * [cells] tem múltiplo de 7 itens; `null` são espaços vazios antes do dia 1 e depois do último dia.
 */
data class CalendarMonth(val firstDay: LocalDate) {

    val cells: List<LocalDate?> by lazy {
        val lastDay = firstDay.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
        val leadingBlanks = firstDay.dayOfWeek.isoDayNumber % 7 // domingo = 0
        val days = (0 until lastDay.day).map { firstDay.plus(it, DateTimeUnit.DAY) }
        val trailingBlanks = (7 - (leadingBlanks + days.size) % 7) % 7
        List(leadingBlanks) { null } + days + List(trailingBlanks) { null }
    }

    fun next(): CalendarMonth = CalendarMonth(firstDay.plus(1, DateTimeUnit.MONTH))

    fun previous(): CalendarMonth = CalendarMonth(firstDay.minus(1, DateTimeUnit.MONTH))

    operator fun contains(date: LocalDate): Boolean = date.year == firstDay.year && date.month == firstDay.month

    companion object {
        fun containing(date: LocalDate): CalendarMonth = CalendarMonth(LocalDate(date.year, date.month, 1))
    }
}
