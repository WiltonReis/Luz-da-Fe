package com.palavradodia.app

import com.palavradodia.core.ads.InterstitialAdConfig
import com.palavradodia.core.ads.InterstitialAdCoordinator
import com.palavradodia.core.ads.InterstitialAdPolicy
import com.palavradodia.core.ads.PacedRewardedAds
import com.palavradodia.core.entitlement.EntitlementStore
import com.palavradodia.core.entitlement.PurchaseVerifier
import com.palavradodia.core.database.AppDatabase
import com.palavradodia.core.platform.BillingClientFacade
import com.palavradodia.core.platform.DailyReminderScheduler
import com.palavradodia.core.platform.GoogleSignInClient
import com.palavradodia.core.platform.RewardedAds
import com.palavradodia.core.platform.ShareLauncher
import com.palavradodia.core.preferences.UserPreferencesStore
import com.palavradodia.core.preferences.local.LocalUserPreferencesStorage
import com.palavradodia.core.session.SessionStore
import com.palavradodia.core.share.ShareTextBuilder
import com.palavradodia.feature.dailyword.data.DailyWordRepository
import com.palavradodia.feature.dailyword.domain.DailyWordAccessPolicy
import com.palavradodia.feature.favorites.data.FavoritesRepository
import com.palavradodia.feature.favorites.data.local.LocalFavoritesRepository
import com.palavradodia.feature.playlists.data.local.LocalPlaylistRepository
import com.palavradodia.feature.playlists.data.PlaylistRepository
import com.palavradodia.feature.prayer.data.PrayerRepository
import com.palavradodia.prototype.PrototypeBillingClient
import com.palavradodia.prototype.PrototypeGoogleSignInClient
import com.palavradodia.prototype.PrototypeVideoAds
import com.palavradodia.prototype.PrototypePurchaseVerifier
import com.palavradodia.prototype.SampleDailyWordRepository
import com.palavradodia.prototype.SamplePrayerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Grafo de dependências manual (D-013: sem biblioteca de DI enquanto o grafo couber nesta classe).
 * Recebe da plataforma apenas o que é nativo; o resto é comum.
 */
class AppContainer(
    val shareLauncher: ShareLauncher,
    applicationId: String,
    /** Quando o app foi instalado (informado pela plataforma); usado para poupar anúncios no 1º dia. */
    installedAt: Instant,
    database: AppDatabase,
    reminderScheduler: DailyReminderScheduler,
) {
    /** Vive enquanto o processo do app: gravações no banco e reagendamento do lembrete. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val prayerRepository: PrayerRepository = SamplePrayerRepository(latencyMillis = 250)
    val dailyWordRepository: DailyWordRepository = SampleDailyWordRepository(latencyMillis = 300)
    val favoritesRepository: FavoritesRepository = LocalFavoritesRepository(database.favoriteDao(), appScope, Clock.System)
    val playlistRepository: PlaylistRepository = LocalPlaylistRepository(database.playlistDao(), appScope, Clock.System)
    val entitlementStore = EntitlementStore()
    val sessionStore = SessionStore()
    val preferencesStore = UserPreferencesStore(
        storage = LocalUserPreferencesStorage(database.userPreferencesDao()),
        scheduler = reminderScheduler,
        scope = appScope,
    )
    val billingClient: BillingClientFacade = PrototypeBillingClient()
    val purchaseVerifier: PurchaseVerifier = PrototypePurchaseVerifier()
    val signInClient: GoogleSignInClient = PrototypeGoogleSignInClient()
    val shareTextBuilder = ShareTextBuilder(applicationId)

    /**
     * Gratuito: últimos 7 dias; Premium: acervo inteiro. [archiveStart] no app real virá do backend
     * (primeira Palavra do Dia publicada); no protótipo os dados de exemplo cobrem qualquer data.
     */
    val dailyWordAccessPolicy = DailyWordAccessPolicy(freeDaysIncludingToday = 7, archiveStart = LocalDate(2026, 1, 1))

    /** Protótipo: anúncios em vídeo simulados. Real: implementações AdMob em androidMain. */
    val prototypeVideoAds = PrototypeVideoAds()

    /** Frequência dos anúncios em tela cheia (D-012). TODO: configuração remota do backend. */
    private val interstitialAdPolicy = InterstitialAdPolicy(InterstitialAdConfig(), installedAt)

    val interstitialAdCoordinator = InterstitialAdCoordinator(
        policy = interstitialAdPolicy,
        ads = prototypeVideoAds.interstitial,
        entitlementStore = entitlementStore,
        clock = Clock.System,
    )

    /** Premiados contam na frequência: depois de um, o intersticial espera. */
    val rewardedAds: RewardedAds = PacedRewardedAds(prototypeVideoAds.rewarded, interstitialAdPolicy, Clock.System)

    /** Data local do dispositivo (D-007). */
    val today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) }
}
