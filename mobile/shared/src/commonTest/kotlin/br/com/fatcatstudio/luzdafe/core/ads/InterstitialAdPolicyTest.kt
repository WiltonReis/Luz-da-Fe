package br.com.fatcatstudio.luzdafe.core.ads

import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class InterstitialAdPolicyTest {

    private val installedAt = Instant.fromEpochSeconds(1_800_000_000)
    private val start = installedAt + 2.days // já fora do primeiro dia
    private val config = InterstitialAdConfig(everyNthView = 5, minInterval = 3.minutes, newUserGracePeriod = 24.hours)

    private fun policy() = InterstitialAdPolicy(config, installedAt)

    private fun InterstitialAdPolicy.views(count: Int, at: Instant, entitlements: Entitlements = Entitlements.Free) =
        List(count) { shouldShowAfterView(at, entitlements) }

    @Test
    fun showsAfterEveryFifthViewForFreeUsers() {
        val policy = policy()
        val decisions = (0 until 10).map { i ->
            val now = start + (i * 5).minutes
            policy.shouldShowAfterView(now, Entitlements.Free).also { show -> if (show) policy.recordFullScreenAd(now) }
        }

        assertEquals(listOf(false, false, false, false, true, false, false, false, false, true), decisions)
    }

    @Test
    fun neverShowsForAdFreeUsers() {
        val policy = policy()

        assertFalse(policy.views(20, start, Entitlements.Premium).any { it })
    }

    @Test
    fun waitsThreeMinutesSinceTheLastFullScreenAd() {
        val policy = policy()
        policy.recordFullScreenAd(start)

        assertEquals(listOf(false, false, false, false, false), policy.views(5, start + 2.minutes))
        assertTrue(policy.shouldShowAfterView(start + 3.minutes + 1.seconds, Entitlements.Free))
    }

    @Test
    fun recentRewardedAdCountsAsFullScreenAdAndRestartsTheCount() {
        val policy = policy()
        policy.views(4, start)

        policy.recordFullScreenAd(start + 1.minutes) // ex.: assistiu a um anúncio premiado

        assertFalse(policy.shouldShowAfterView(start + 10.minutes, Entitlements.Free)) // contagem recomeçou (1/5)
    }

    @Test
    fun neverShowsDuringTheFirstDayAfterInstallAndDoesNotAccumulateViews() {
        val policy = policy()
        val firstDay = installedAt + 1.hours

        assertFalse(policy.views(12, firstDay).any { it })
        // Depois do primeiro dia a contagem começa do zero: não dispara logo na primeira oração.
        assertFalse(policy.shouldShowAfterView(installedAt + 25.hours, Entitlements.Free))
    }

    @Test
    fun adNotShownKeepsCountingSoNextViewTriesAgain() {
        val policy = policy()
        policy.views(4, start)
        assertTrue(policy.shouldShowAfterView(start, Entitlements.Free))
        // recordFullScreenAd não chamado: anúncio indisponível

        assertTrue(policy.shouldShowAfterView(start + 1.seconds, Entitlements.Free))
    }
}
