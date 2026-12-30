package br.com.fatcatstudio.luzdafe.core.designsystem

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class CalendarMonthTest {

    @Test
    fun octoberTwentyTwentySixStartsOnThursdayInSundayFirstWeek() {
        val month = CalendarMonth.containing(LocalDate(2026, 10, 21))

        // 1º/10/2026 é quinta-feira: domingo..quarta ficam vazios.
        assertEquals(List(4) { null }, month.cells.take(4))
        assertEquals(LocalDate(2026, 10, 1), month.cells[4])
        assertEquals(LocalDate(2026, 10, 31), month.cells.filterNotNull().last())
        assertEquals(31, month.cells.filterNotNull().size)
        assertEquals(0, month.cells.size % 7)
    }

    @Test
    fun handlesLeapYearFebruary() {
        val month = CalendarMonth.containing(LocalDate(2028, 2, 10))

        assertEquals(29, month.cells.filterNotNull().size)
    }

    @Test
    fun navigatesAcrossYearBoundary() {
        val december = CalendarMonth.containing(LocalDate(2026, 12, 5))

        assertEquals(LocalDate(2027, 1, 1), december.next().firstDay)
        assertEquals(LocalDate(2026, 11, 1), december.previous().firstDay)
    }

    @Test
    fun monthStartingOnSundayHasNoLeadingBlanks() {
        val month = CalendarMonth.containing(LocalDate(2026, 11, 15)) // 1º/11/2026 é domingo

        assertEquals(LocalDate(2026, 11, 1), month.cells.first())
    }
}
