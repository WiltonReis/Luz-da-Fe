package br.com.fatcatstudio.luzdafe.prototype

import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.entitlement.PurchaseVerifier
import br.com.fatcatstudio.luzdafe.core.platform.BillingClientFacade
import br.com.fatcatstudio.luzdafe.core.platform.BillingPeriod
import br.com.fatcatstudio.luzdafe.core.platform.GoogleSignInClient
import br.com.fatcatstudio.luzdafe.core.platform.PremiumOffer
import br.com.fatcatstudio.luzdafe.core.platform.PurchaseResult
import br.com.fatcatstudio.luzdafe.core.platform.SignInResult
import kotlinx.coroutines.delay

/*
 * Simulações usadas apenas no protótipo visual. Nenhuma conversa com Google, Play ou backend acontece.
 * Serão substituídas por: Credential Manager, Play Billing Library e chamadas ao backend.
 */

class PrototypeBillingClient : BillingClientFacade {
    // Simula o ProductDetails da Play Store: o preço vem "da loja", não da UI.
    // Só o plano mensal existe hoje; plano anual depende de D-018.
    override suspend fun getPremiumOffers(): List<PremiumOffer> {
        delay(400)
        return listOf(
            PremiumOffer(
                productId = "premium",
                basePlanId = "monthly",
                formattedPrice = "R$ 7,90",
                billingPeriod = BillingPeriod.MONTHLY,
            ),
        )
    }

    override suspend fun purchase(offer: PremiumOffer): PurchaseResult {
        delay(900)
        return PurchaseResult.Success(purchaseToken = "prototype-token")
    }
}

class PrototypePurchaseVerifier : PurchaseVerifier {
    override suspend fun verify(purchaseToken: String): Entitlements {
        delay(500)
        return Entitlements.Premium
    }
}

class PrototypeGoogleSignInClient : GoogleSignInClient {
    override suspend fun signIn(): SignInResult {
        delay(700)
        return SignInResult.Success(idToken = "prototype-id-token", displayName = "Usuário de teste")
    }
}
