package br.com.fatcatstudio.luzdafe.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.fatcatstudio.luzdafe.core.entitlement.Plan
import br.com.fatcatstudio.luzdafe.core.session.UserSession
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.account_without_name
import br.com.fatcatstudio.luzdafe.resources.greeting_afternoon
import br.com.fatcatstudio.luzdafe.resources.greeting_evening
import br.com.fatcatstudio.luzdafe.resources.greeting_morning
import br.com.fatcatstudio.luzdafe.resources.header_guest
import br.com.fatcatstudio.luzdafe.resources.header_open_profile
import br.com.fatcatstudio.luzdafe.resources.header_plan_description
import br.com.fatcatstudio.luzdafe.resources.header_plan_free
import br.com.fatcatstudio.luzdafe.resources.header_plan_premium
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

/**
 * Cabeçalho das abas principais: quem está usando o app e qual o plano.
 * O selo do plano abre a tela de Planos; o avatar abre o Perfil.
 */
@Composable
fun AppHeader(
    session: UserSession?,
    plan: Plan,
    onOpenPlans: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.background)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(session, isPremium = plan == Plan.PREMIUM, onClick = onOpenProfile)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    greeting(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer.copy(alpha = 0.7f),
                )
                Text(
                    session?.let { it.displayName ?: stringResource(Res.string.account_without_name) } ?: stringResource(Res.string.header_guest),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            PlanBadge(plan, onClick = onOpenPlans)
        }
    }
}

@Composable
private fun greeting(): String {
    val hour = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
    return stringResource(
        when (hour) {
            in 5..11 -> Res.string.greeting_morning
            in 12..17 -> Res.string.greeting_afternoon
            else -> Res.string.greeting_evening
        },
    )
}

@Composable
private fun Avatar(session: UserSession?, isPremium: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val ring = if (isPremium) colors.secondary else colors.surface
    val description = stringResource(Res.string.header_open_profile)
    Box(
        Modifier
            .size(48.dp)
            .border(2.dp, ring, CircleShape)
            .padding(3.dp)
            .clip(CircleShape)
            .background(colors.primary)
            .clickable(onClick = onClick, role = Role.Button)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        val initial = session?.displayName?.trim()?.firstOrNull()?.uppercaseChar()
        if (initial != null) {
            Text(
                initial.toString(),
                color = colors.onPrimary,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
            )
        } else {
            Icon(Icons.Filled.Person, contentDescription = null, tint = colors.onPrimary)
        }
    }
}

@Composable
private fun PlanBadge(plan: Plan, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val premium = plan == Plan.PREMIUM
    val label = stringResource(if (premium) Res.string.header_plan_premium else Res.string.header_plan_free)
    val description = stringResource(Res.string.header_plan_description, label)
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (premium) colors.secondary else colors.surface,
        contentColor = if (premium) colors.onSecondary else colors.onSurface,
        border = if (premium) null else BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = if (premium) 2.dp else 0.dp,
        modifier = Modifier.semantics { contentDescription = description },
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = if (premium) colors.onSecondary else colors.secondary,
                modifier = Modifier.size(18.dp),
            )
            Text(label, style = MaterialTheme.typography.labelLarge)
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
