package br.com.fatcatstudio.luzdafe.core.ads

import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.platform.AdShowResult
import br.com.fatcatstudio.luzdafe.core.platform.InterstitialAds
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAdResult
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAds
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class InterstitialAdCoordinatorTest {

    private val installedAt = Instant.fromEpochSeconds(1_800_000_000)
    private val clock = FakeClock(installedAt + 2.days)
    private val entitlements = EntitlementStore()
    private val policy = InterstitialAdPolicy(
        InterstitialAdConfig(everyNthView = 5, minInterval = 3.minutes, newUserGracePeriod = 24.hours),
        installedAt,
    )

    private fun coordinator(ads: FakeInterstitialAds) = InterstitialAdCoordinator(policy, ads, entitlements, clock)

    @Test
    fun showsAfterTheFifthPrayerIsClosed() = runTest {
        val ads = FakeInterstitialAds(AdShowResult.SHOWN)
        val coordinator = coordinator(ads)

        repeat(5) { coordinator.afterContentViewed(); clock.advance(1.minutes) }

        assertEquals(1, ads.showCalls)
    }

    @Test
    fun premiumUserNeverSeesInterstitial() = runTest {
        entitlements.update(Entitlements.Premium)
        val ads = FakeInterstitialAds(AdShowResult.SHOWN)
        val coordinator = coordinator(ads)

        repeat(20) { coordinator.afterContentViewed(); clock.advance(5.minutes) }

        assertEquals(0, ads.showCalls)
    }

    @Test
    fun unavailableAdIsRetriedOnNextView() = runTest {
        val ads = FakeInterstitialAds(AdShowResult.NOT_AVAILABLE)
        val coordinator = coordinator(ads)

        repeat(6) { coordinator.afterContentViewed(); clock.advance(1.minutes) }

        assertEquals(2, ads.showCalls) // 5ª falhou; 6ª tenta de novo
    }

    @Test
    fun watchingARewardedAdPostponesTheInterstitial() = runTest {
        val interstitial = FakeInterstitialAds(AdShowResult.SHOWN)
        val coordinator = coordinator(interstitial)
        val rewarded = PacedRewardedAds(FakeRewardedAds(RewardedAdResult.REWARD_EARNED), policy, clock)

        repeat(4) { coordinator.afterContentViewed() }
        rewarded.show() // ex.: ouviu uma oração com anúncio
        coordinator.afterContentViewed()

        assertEquals(0, interstitial.showCalls)
    }

    @Test
    fun rewardedAdThatWasNotAvailableDoesNotCount() = runTest {
        val interstitial = FakeInterstitialAds(AdShowResult.SHOWN)
        val coordinator = coordinator(interstitial)
        val rewarded = PacedRewardedAds(FakeRewardedAds(RewardedAdResult.NOT_AVAILABLE), policy, clock)

        repeat(4) { coordinator.afterContentViewed() }
        rewarded.show()
        coordinator.afterContentViewed()

        assertEquals(1, interstitial.showCalls)
    }

    private class FakeInterstitialAds(private val result: AdShowResult) : InterstitialAds {
        var showCalls = 0
        override suspend fun show(): AdShowResult {
            showCalls++
            return result
        }
    }

    private class FakeRewardedAds(private val result: RewardedAdResult) : RewardedAds {
        override suspend fun show() = result
    }

    private class FakeClock(private var now: Instant) : Clock {
        override fun now(): Instant = now
        fun advance(duration: kotlin.time.Duration) {
            now += duration
        }
    }
}
