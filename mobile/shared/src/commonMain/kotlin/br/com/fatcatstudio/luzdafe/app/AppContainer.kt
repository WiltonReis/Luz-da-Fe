package br.com.fatcatstudio.luzdafe.app

import br.com.fatcatstudio.luzdafe.core.ads.InterstitialAdConfig
import br.com.fatcatstudio.luzdafe.core.ads.InterstitialAdCoordinator
import br.com.fatcatstudio.luzdafe.core.ads.InterstitialAdPolicy
import br.com.fatcatstudio.luzdafe.core.ads.PacedRewardedAds
import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.entitlement.PurchaseVerifier
import br.com.fatcatstudio.luzdafe.core.database.AppDatabase
import br.com.fatcatstudio.luzdafe.core.network.AuthApi
import br.com.fatcatstudio.luzdafe.core.platform.BillingClientFacade
import br.com.fatcatstudio.luzdafe.core.platform.DailyReminderScheduler
import br.com.fatcatstudio.luzdafe.core.platform.GoogleSignInClient
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAds
import br.com.fatcatstudio.luzdafe.core.platform.SecureTokenStorage
import br.com.fatcatstudio.luzdafe.core.platform.ShareLauncher
import br.com.fatcatstudio.luzdafe.core.preferences.UserPreferencesStore
import br.com.fatcatstudio.luzdafe.core.preferences.local.LocalUserPreferencesStorage
import br.com.fatcatstudio.luzdafe.core.session.SessionManager
import br.com.fatcatstudio.luzdafe.core.session.SessionStore
import br.com.fatcatstudio.luzdafe.core.share.ShareTextBuilder
import br.com.fatcatstudio.luzdafe.feature.dailyword.data.DailyWordRepository
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWordAccessPolicy
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoritesRepository
import br.com.fatcatstudio.luzdafe.feature.favorites.data.local.LocalFavoritesRepository
import br.com.fatcatstudio.luzdafe.feature.playlists.data.local.LocalPlaylistRepository
import br.com.fatcatstudio.luzdafe.feature.playlists.data.PlaylistRepository
import br.com.fatcatstudio.luzdafe.feature.prayer.data.PrayerRepository
import br.com.fatcatstudio.luzdafe.prototype.PrototypeBillingClient
import br.com.fatcatstudio.luzdafe.prototype.PrototypeVideoAds
import br.com.fatcatstudio.luzdafe.prototype.PrototypePurchaseVerifier
import br.com.fatcatstudio.luzdafe.prototype.SampleDailyWordRepository
import br.com.fatcatstudio.luzdafe.prototype.SamplePrayerRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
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
    googleSignInClient: GoogleSignInClient,
    tokenStorage: SecureTokenStorage,
    httpClient: HttpClient,
    /** Endereço do backend, definido por build type em `androidApp`. */
    apiBaseUrl: String,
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
    val sessionManager = SessionManager(AuthApi(httpClient, apiBaseUrl), googleSignInClient, tokenStorage, sessionStore)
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

    /** Exclusão de conta: o aparelho também esquece o que era da pessoa (docs/privacy.md). */
    fun clearLocalData() {
        favoritesRepository.clear()
        playlistRepository.clear()
        entitlementStore.update(Entitlements.Free)
    }

    init {
        appScope.launch { sessionManager.restore() }
    }
}
