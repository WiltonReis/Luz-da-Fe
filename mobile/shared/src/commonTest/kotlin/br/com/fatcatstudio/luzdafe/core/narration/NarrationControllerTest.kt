package br.com.fatcatstudio.luzdafe.core.narration

import br.com.fatcatstudio.luzdafe.core.ads.UnlockProblem
import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAdResult
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NarrationControllerTest {

    private val entitlements = EntitlementStore()
    private val ads = FakeRewardedAds(RewardedAdResult.REWARD_EARNED)
    private val text = List(150) { "palavra" }.joinToString(" ") // ~1 min narrado

    private fun TestScope.controller(rewardedAds: RewardedAds? = ads) =
        NarrationController(backgroundScope, entitlements, rewardedAds).also {
            it.setText(text)
            runCurrent()
        }

    private val NarrationController.now get() = state.value

    @Test
    fun premiumUserPlaysImmediately() = runTest {
        entitlements.update(Entitlements.Premium)
        val player = controller()

        player.togglePlay()
        advanceTimeBy(1_000)
        runCurrent()

        assertEquals(NarrationAccess.PREMIUM, player.now.access)
        assertTrue(player.now.isPlaying)
        assertEquals(1_000, player.now.positionMillis)
        assertEquals(0, ads.showCalls)
    }

    @Test
    fun freeUserIsOfferedAnAdInsteadOfPlaying() = runTest {
        val player = controller()

        player.togglePlay()
        runCurrent()

        assertEquals(NarrationAccess.AD_REQUIRED, player.now.access)
        assertTrue(player.now.isOfferingAd)
        assertFalse(player.now.isPlaying)
        assertEquals(0, ads.showCalls) // só depois de aceitar
    }

    @Test
    fun watchingTheAdToTheEndStartsPlayback() = runTest {
        val player = controller()
        player.togglePlay()

        player.watchAdToListen()
        advanceTimeBy(1_000)
        runCurrent()

        assertEquals(NarrationAccess.UNLOCKED_BY_AD, player.now.access)
        assertFalse(player.now.isOfferingAd)
        assertTrue(player.now.isPlaying)
    }

    @Test
    fun afterUnlockingCanPauseAndResumeWithoutAnotherAd() = runTest {
        val player = controller()
        player.togglePlay()
        player.watchAdToListen()
        runCurrent()

        player.togglePlay() // pausa
        player.togglePlay() // retoma
        runCurrent()

        assertTrue(player.now.isPlaying)
        assertEquals(1, ads.showCalls)
    }

    @Test
    fun closingTheAdEarlyDoesNotPlay() = runTest {
        ads.result = RewardedAdResult.DISMISSED_EARLY
        val player = controller()
        player.togglePlay()

        player.watchAdToListen()
        runCurrent()

        assertFalse(player.now.isPlaying)
        assertTrue(player.now.isOfferingAd)
        assertEquals(UnlockProblem.AD_NOT_COMPLETED, player.now.unlockProblem)
    }

    @Test
    fun releasingRelocksSoListeningAgainNeedsAnotherAd() = runTest {
        val player = controller()
        player.togglePlay()
        player.watchAdToListen()
        runCurrent()

        player.release()
        player.togglePlay()
        runCurrent()

        assertFalse(player.now.isPlaying)
        assertTrue(player.now.isOfferingAd)
    }

    @Test
    fun withoutRewardedAdsFreeUserNeedsPremium() = runTest {
        val player = controller(rewardedAds = null)

        player.togglePlay()
        runCurrent()

        assertEquals(NarrationAccess.PREMIUM_REQUIRED, player.now.access)
        assertFalse(player.now.isOfferingAd)
        assertFalse(player.now.isPlaying)
    }

    @Test
    fun dismissingTheOfferClearsIt() = runTest {
        val player = controller()
        player.togglePlay()

        player.dismissOffer()
        runCurrent()

        assertFalse(player.now.isOfferingAd)
        assertNull(player.now.unlockProblem)
    }

    @Test
    fun newTextResetsProgressAndStops() = runTest {
        entitlements.update(Entitlements.Premium)
        val player = controller()
        player.togglePlay()
        advanceTimeBy(2_000)

        player.setText("curto texto")
        runCurrent()

        assertFalse(player.now.isPlaying)
        assertEquals(0, player.now.positionMillis)
        assertEquals(estimateNarrationMillis("curto texto"), player.now.durationMillis)
    }

    private class FakeRewardedAds(var result: RewardedAdResult) : RewardedAds {
        var showCalls = 0
        override suspend fun show(): RewardedAdResult {
            showCalls++
            return result
        }
    }
}
