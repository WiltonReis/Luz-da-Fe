package br.com.fatcatstudio.luzdafe.feature.premium

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.fatcatstudio.luzdafe.app.AppContainer
import br.com.fatcatstudio.luzdafe.core.designsystem.LoadingBox
import br.com.fatcatstudio.luzdafe.core.designsystem.PalavraTopBar
import br.com.fatcatstudio.luzdafe.core.session.SignInProblemText
import br.com.fatcatstudio.luzdafe.core.entitlement.Plan
import br.com.fatcatstudio.luzdafe.core.platform.BillingPeriod
import br.com.fatcatstudio.luzdafe.core.platform.PremiumOffer
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.plan_free_feature_ads
import br.com.fatcatstudio.luzdafe.resources.plan_free_feature_daily_word
import br.com.fatcatstudio.luzdafe.resources.plan_free_feature_prayers
import br.com.fatcatstudio.luzdafe.resources.plan_free_feature_reminder
import br.com.fatcatstudio.luzdafe.resources.plan_free_name
import br.com.fatcatstudio.luzdafe.resources.plan_free_price
import br.com.fatcatstudio.luzdafe.resources.plan_manage_in_store
import br.com.fatcatstudio.luzdafe.resources.plan_period_monthly
import br.com.fatcatstudio.luzdafe.resources.plan_period_yearly
import br.com.fatcatstudio.luzdafe.resources.plan_premium_feature_everything_free
import br.com.fatcatstudio.luzdafe.resources.plan_premium_name
import br.com.fatcatstudio.luzdafe.resources.plan_price_suffix_monthly
import br.com.fatcatstudio.luzdafe.resources.plan_price_suffix_yearly
import br.com.fatcatstudio.luzdafe.resources.plan_subscribe
import br.com.fatcatstudio.luzdafe.resources.plans_current_badge
import br.com.fatcatstudio.luzdafe.resources.plans_free_downgrade_hint
import br.com.fatcatstudio.luzdafe.resources.plans_no_offers
import br.com.fatcatstudio.luzdafe.resources.plans_subtitle
import br.com.fatcatstudio.luzdafe.resources.plans_title
import br.com.fatcatstudio.luzdafe.resources.premium_benefit_archive
import br.com.fatcatstudio.luzdafe.resources.premium_benefit_audio
import br.com.fatcatstudio.luzdafe.resources.premium_benefit_no_ads
import br.com.fatcatstudio.luzdafe.resources.premium_benefit_support
import br.com.fatcatstudio.luzdafe.resources.premium_cancel_anytime
import br.com.fatcatstudio.luzdafe.resources.premium_purchase_failed
import br.com.fatcatstudio.luzdafe.resources.premium_sign_in_to_subscribe
import br.com.fatcatstudio.luzdafe.resources.prototype_banner
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlansRoute(container: AppContainer, onBack: () -> Unit) {
    val viewModel = viewModel {
        PlansViewModel(
            container.billingClient,
            container.purchaseVerifier,
            container.sessionManager::signIn,
            container.entitlementStore,
            container.sessionStore,
        )
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PlansScreen(state, onBack = onBack, onSubscribe = viewModel::subscribe)
}

@Composable
fun PlansScreen(state: PlansUiState, onBack: () -> Unit, onSubscribe: (PremiumOffer) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PalavraTopBar(title = stringResource(Res.string.plans_title), onBack = onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(Res.string.plans_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            FreePlanCard(isCurrent = state.currentPlan == Plan.FREE)

            when {
                state.isLoadingOffers -> LoadingBox()
                state.offers.isEmpty() -> Text(stringResource(Res.string.plans_no_offers))
                else -> state.offers.forEach { offer ->
                    PremiumPlanCard(
                        offer = offer,
                        isCurrent = state.currentPlan == Plan.PREMIUM,
                        isPurchasing = state.purchasingBasePlanId == offer.basePlanId,
                        enabled = !state.isBusy,
                        signedIn = state.session != null,
                        onSubscribe = { onSubscribe(offer) },
                    )
                }
            }

            state.signInProblem?.let { SignInProblemText(it) }
            if (state.purchaseFailed) {
                Text(stringResource(Res.string.premium_purchase_failed), color = MaterialTheme.colorScheme.error)
            }

            Text(
                stringResource(
                    if (state.currentPlan == Plan.PREMIUM) Res.string.plans_free_downgrade_hint else Res.string.premium_cancel_anytime,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                stringResource(Res.string.prototype_banner),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FreePlanCard(isCurrent: Boolean) {
    PlanCard(highlighted = false, isCurrent = isCurrent) {
        PlanHeader(
            name = stringResource(Res.string.plan_free_name),
            price = stringResource(Res.string.plan_free_price),
            priceSuffix = null,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Feature(stringResource(Res.string.plan_free_feature_daily_word))
        Feature(stringResource(Res.string.plan_free_feature_prayers))
        Feature(stringResource(Res.string.plan_free_feature_reminder))
        Feature(stringResource(Res.string.plan_free_feature_ads), included = false)
    }
}

@Composable
private fun PremiumPlanCard(
    offer: PremiumOffer,
    isCurrent: Boolean,
    isPurchasing: Boolean,
    enabled: Boolean,
    signedIn: Boolean,
    onSubscribe: () -> Unit,
) {
    val period = when (offer.billingPeriod) {
        BillingPeriod.MONTHLY -> Res.string.plan_period_monthly
        BillingPeriod.YEARLY -> Res.string.plan_period_yearly
    }
    val suffix = when (offer.billingPeriod) {
        BillingPeriod.MONTHLY -> Res.string.plan_price_suffix_monthly
        BillingPeriod.YEARLY -> Res.string.plan_price_suffix_yearly
    }
    PlanCard(highlighted = true, isCurrent = isCurrent) {
        PlanHeader(
            name = "${stringResource(Res.string.plan_premium_name)} · ${stringResource(period)}",
            price = offer.formattedPrice,
            priceSuffix = stringResource(suffix),
            premium = true,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Feature(stringResource(Res.string.plan_premium_feature_everything_free))
        Feature(stringResource(Res.string.premium_benefit_no_ads))
        Feature(stringResource(Res.string.premium_benefit_archive))
        Feature(stringResource(Res.string.premium_benefit_support))
        Feature(stringResource(Res.string.premium_benefit_audio))
        if (isCurrent) {
            Text(
                stringResource(Res.string.plan_manage_in_store),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Button(
                onClick = onSubscribe,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                if (isPurchasing) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(if (signedIn) Res.string.plan_subscribe else Res.string.premium_sign_in_to_subscribe))
                }
            }
        }
    }
}

@Composable
private fun PlanCard(highlighted: Boolean, isCurrent: Boolean, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) colors.surfaceContainerLow else colors.surface,
        ),
        border = when {
            isCurrent -> BorderStroke(2.dp, colors.primary)
            highlighted -> BorderStroke(2.dp, colors.secondary)
            else -> BorderStroke(1.dp, colors.outlineVariant)
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isCurrent) CurrentPlanBadge()
            content()
        }
    }
}

@Composable
private fun PlanHeader(name: String, price: String, priceSuffix: String?, premium: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (premium) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        }
        Text(name, style = MaterialTheme.typography.titleLarge)
    }
    Row(verticalAlignment = Alignment.Bottom) {
        Text(price, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        if (priceSuffix != null) {
            Text(
                priceSuffix,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp, bottom = 4.dp),
            )
        }
    }
}

@Composable
private fun CurrentPlanBadge() {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
        Text(
            stringResource(Res.string.plans_current_badge),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun Feature(text: String, included: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(
            if (included) Icons.Filled.Check else Icons.Filled.Close,
            contentDescription = null,
            tint = if (included) colors.primary else colors.outline,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (included) colors.onSurface else colors.onSurfaceVariant,
        )
    }
}
