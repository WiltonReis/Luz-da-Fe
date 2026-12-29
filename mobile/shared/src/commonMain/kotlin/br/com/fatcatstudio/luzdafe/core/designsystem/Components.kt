package br.com.fatcatstudio.luzdafe.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.action_back
import br.com.fatcatstudio.luzdafe.resources.action_favorite
import br.com.fatcatstudio.luzdafe.resources.action_share
import br.com.fatcatstudio.luzdafe.resources.action_unfavorite
import br.com.fatcatstudio.luzdafe.resources.ad_label
import br.com.fatcatstudio.luzdafe.resources.ad_placeholder
import br.com.fatcatstudio.luzdafe.resources.ad_remove
import org.jetbrains.compose.resources.stringResource

/** Top bar sem insets próprios: o Scaffold raiz já aplica o inset da status bar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PalavraTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable () -> Unit = {}) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_back))
                }
            }
        },
        actions = { actions() },
        windowInsets = WindowInsets(0.dp),
    )
}

@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
    )
}

@Composable
fun FavoriteButton(isFavorite: Boolean, onToggle: () -> Unit) {
    IconButton(onClick = onToggle) {
        if (isFavorite) {
            Icon(
                Icons.Filled.Favorite,
                contentDescription = stringResource(Res.string.action_unfavorite),
                tint = MaterialTheme.colorScheme.error,
            )
        } else {
            Icon(Icons.Filled.FavoriteBorder, contentDescription = stringResource(Res.string.action_favorite))
        }
    }
}

@Composable
fun ShareButton(onShare: () -> Unit) {
    IconButton(onClick = onShare) {
        Icon(Icons.Filled.Share, contentDescription = stringResource(Res.string.action_share))
    }
}

/**
 * Lugar do banner do AdMob. No protótipo é só um placeholder; a implementação real será um slot de
 * plataforma (androidMain) carregado após consentimento UMP — docs/monetization.md.
 */
@Composable
fun AdBannerPlaceholder(onRemoveAds: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(Res.string.ad_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                )
                Text(
                    stringResource(Res.string.ad_placeholder),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onRemoveAds) { Text(stringResource(Res.string.ad_remove)) }
        }
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
