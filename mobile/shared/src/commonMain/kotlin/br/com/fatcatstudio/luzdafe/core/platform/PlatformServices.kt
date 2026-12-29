package br.com.fatcatstudio.luzdafe.core.platform

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.datetime.LocalTime

/** Abre o compartilhamento nativo (Android Sharesheet; futuramente UIActivityViewController). */
interface ShareLauncher {
    fun shareText(text: String)

    /** Compartilha a imagem com [text] como legenda (WhatsApp, Instagram etc. mostram os dois). */
    suspend fun shareImage(image: ImageBitmap, text: String)
}

/**
 * Agenda o lembrete diário local (D-009). Android: WorkManager. Agendar de novo substitui o anterior
 * e recalcula o próximo disparo; nada é enviado a servidor.
 */
interface DailyReminderScheduler {
    fun schedule(time: LocalTime)
    fun cancel()
}

/** Permissão do sistema para mostrar notificações (Android 13+ pede ao usuário; antes, vem ligada). */
interface NotificationPermission {
    fun isGranted(): Boolean

    /** Mostra o pedido do sistema. Se o usuário já negou de vez, devolve `false` sem perguntar. */
    suspend fun request(): Boolean

    /** Abre as configurações de notificação do app (quando o pedido não pode mais ser mostrado). */
    fun openSystemSettings()
}

/** Fachada da loja de assinaturas (Google Play Billing hoje; StoreKit no futuro). */
interface BillingClientFacade {
    /** Planos-base disponíveis na loja (na Play: os base plans do produto de assinatura). */
    suspend fun getPremiumOffers(): List<PremiumOffer>
    suspend fun purchase(offer: PremiumOffer): PurchaseResult
}

/** [formattedPrice] vem sempre da loja, já formatado na moeda do usuário — nunca hardcoded. */
data class PremiumOffer(
    val productId: String,
    val basePlanId: String,
    val formattedPrice: String,
    val billingPeriod: BillingPeriod,
)

enum class BillingPeriod { MONTHLY, YEARLY }

sealed interface PurchaseResult {
    data class Success(val purchaseToken: String) : PurchaseResult
    data object Cancelled : PurchaseResult
    data class Failed(val reason: String) : PurchaseResult
}

/**
 * Anúncio intersticial em tela cheia (imagem ou vídeo). Android: Google Mobile Ads `InterstitialAd`,
 * pré-carregado pela implementação e exibido só após o consentimento UMP (docs/monetization.md).
 * Suspende até o usuário fechar o anúncio.
 */
interface InterstitialAds {
    suspend fun show(): AdShowResult
}

enum class AdShowResult { SHOWN, NOT_AVAILABLE }

/**
 * Anúncio premiado (rewarded): o usuário escolhe assistir e recebe uma recompensa ao final.
 * Android: Google Mobile Ads `RewardedAd`. Política AdMob: exibir só após opt-in explícito,
 * informando a recompensa; fechar antes do fim não pode penalizar o usuário.
 */
interface RewardedAds {
    suspend fun show(): RewardedAdResult
}

enum class RewardedAdResult { REWARD_EARNED, DISMISSED_EARLY, NOT_AVAILABLE }

/** Login com Google (Credential Manager no Android). Devolve o ID token que será validado pelo backend. */
interface GoogleSignInClient {
    suspend fun signIn(): SignInResult
}

sealed interface SignInResult {
    data class Success(val idToken: String, val displayName: String) : SignInResult
    data object Cancelled : SignInResult
    data class Failed(val reason: String) : SignInResult
}
