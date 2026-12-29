package br.com.fatcatstudio.luzdafe.feature.dailyword.domain

import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DailyWordDomainTest {

    private val today = LocalDate(2026, 10, 21)
    private val archiveStart = LocalDate(2026, 1, 1)
    private val policy = DailyWordAccessPolicy(freeDaysIncludingToday = 7, archiveStart = archiveStart)

    private fun free(date: LocalDate) = policy.access(date, today, Entitlements.Free)
    private fun premium(date: LocalDate) = policy.access(date, today, Entitlements.Premium)

    @Test
    fun freeUserAccessesTodayAndPreviousSixDays() {
        assertEquals(DailyWordAccess.AVAILABLE, free(today))
        assertEquals(DailyWordAccess.AVAILABLE, free(LocalDate(2026, 10, 15)))
        assertEquals(LocalDate(2026, 10, 15), policy.earliestAccessibleDate(today, Entitlements.Free))
    }

    @Test
    fun olderDaysAreLockedForFreeUser() {
        assertEquals(DailyWordAccess.LOCKED, free(LocalDate(2026, 10, 14)))
        assertEquals(DailyWordAccess.LOCKED, free(archiveStart))
    }

    @Test
    fun premiumUserAccessesWholeArchive() {
        assertEquals(DailyWordAccess.AVAILABLE, premium(LocalDate(2026, 10, 14)))
        assertEquals(DailyWordAccess.AVAILABLE, premium(archiveStart))
        assertEquals(archiveStart, policy.earliestAccessibleDate(today, Entitlements.Premium))
    }

    @Test
    fun futureDatesAndDatesBeforeArchiveAreUnavailableForEveryone() {
        val tomorrow = LocalDate(2026, 10, 22)
        val beforeArchive = LocalDate(2025, 12, 31)

        assertEquals(DailyWordAccess.UNAVAILABLE, free(tomorrow))
        assertEquals(DailyWordAccess.UNAVAILABLE, premium(tomorrow))
        assertEquals(DailyWordAccess.UNAVAILABLE, free(beforeArchive))
        assertEquals(DailyWordAccess.UNAVAILABLE, premium(beforeArchive))
    }

    @Test
    fun freeWindowNeverStartsBeforeArchive() {
        val earlyToday = LocalDate(2026, 1, 3)

        assertEquals(archiveStart, policy.earliestAccessibleDate(earlyToday, Entitlements.Free))
    }

    @Test
    fun referenceLabelFormatsSingleVerseAndRange() {
        assertEquals("Isaías 41:10", PassageReference("Isaías", 41, 10).label)
        assertEquals("Salmos 23:1-4", PassageReference("Salmos", 23, 1, 4).label)
    }

    @Test
    fun referenceRejectsInvertedRange() {
        assertFailsWith<IllegalArgumentException> { PassageReference("Salmos", 23, 4, 1) }
    }
}
