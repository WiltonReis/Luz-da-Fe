package br.com.fatcatstudio.luzdafe.feature.prayer.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.fatcatstudio.luzdafe.app.AppContainer
import br.com.fatcatstudio.luzdafe.core.designsystem.AdBannerPlaceholder
import br.com.fatcatstudio.luzdafe.core.designsystem.AddToPlaylistButton
import br.com.fatcatstudio.luzdafe.core.designsystem.FavoriteButton
import br.com.fatcatstudio.luzdafe.core.designsystem.LoadingBox
import br.com.fatcatstudio.luzdafe.core.designsystem.NarrationPlayerBar
import br.com.fatcatstudio.luzdafe.core.designsystem.PalavraTopBar
import br.com.fatcatstudio.luzdafe.core.designsystem.RewardedAdOfferDialog
import br.com.fatcatstudio.luzdafe.core.designsystem.ScriptureTextStyle
import br.com.fatcatstudio.luzdafe.core.designsystem.SectionLabel
import br.com.fatcatstudio.luzdafe.core.designsystem.ShareButton
import br.com.fatcatstudio.luzdafe.core.designsystem.label
import br.com.fatcatstudio.luzdafe.core.entitlement.Feature
import br.com.fatcatstudio.luzdafe.core.share.ShareCopy
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCollection
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.readingMinutes
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.prayer_listen_offer_body
import br.com.fatcatstudio.luzdafe.resources.prayer_listen_offer_title
import br.com.fatcatstudio.luzdafe.resources.prayer_listen_premium_hint
import br.com.fatcatstudio.luzdafe.resources.prayer_listen_title
import br.com.fatcatstudio.luzdafe.resources.prayer_not_found
import br.com.fatcatstudio.luzdafe.resources.prayer_reading_time
import br.com.fatcatstudio.luzdafe.resources.prayer_traditional_label
import br.com.fatcatstudio.luzdafe.resources.prayers_all
import br.com.fatcatstudio.luzdafe.resources.prayers_tab_everyday
import br.com.fatcatstudio.luzdafe.resources.prayers_tab_traditional
import br.com.fatcatstudio.luzdafe.resources.prayers_title
import br.com.fatcatstudio.luzdafe.resources.share_download
import br.com.fatcatstudio.luzdafe.resources.share_invite
import org.jetbrains.compose.resources.stringResource

@Composable
fun PrayersRoute(container: AppContainer, onOpenPrayer: (String) -> Unit, onAddToPlaylist: (String) -> Unit) {
    val viewModel = viewModel { PrayersViewModel(container.prayerRepository, container.favoritesRepository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PrayersScreen(
        state = state,
        onSelectCollection = viewModel::selectCollection,
        onSelectCategory = viewModel::selectCategory,
        onToggleFavorite = viewModel::toggleFavorite,
        onOpenPrayer = onOpenPrayer,
        onAddToPlaylist = onAddToPlaylist,
    )
}

@Composable
fun PrayersScreen(
    state: PrayersUiState,
    onSelectCollection: (PrayerCollection) -> Unit,
    onSelectCategory: (PrayerCategory?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenPrayer: (String) -> Unit,
    onAddToPlaylist: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        PalavraTopBar(stringResource(Res.string.prayers_title))

        val tabs = listOf(
            PrayerCollection.EVERYDAY to Res.string.prayers_tab_everyday,
            PrayerCollection.TRADITIONAL to Res.string.prayers_tab_traditional,
        )
        PrimaryTabRow(
            selectedTabIndex = tabs.indexOfFirst { it.first == state.collection },
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            tabs.forEach { (collection, label) ->
                Tab(
                    selected = state.collection == collection,
                    onClick = { onSelectCollection(collection) },
                    text = { Text(stringResource(label), style = MaterialTheme.typography.titleSmall) },
                )
            }
        }

        if (state.collection == PrayerCollection.EVERYDAY) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text(stringResource(Res.string.prayers_all)) },
                )
                PrayerCategory.entries.forEach { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(stringResource(category.label())) },
                    )
                }
            }
        }

        if (state.isLoading) {
            LoadingBox()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.prayers, key = { it.id }) { prayer ->
                    PrayerCard(
                        prayer = prayer,
                        onClick = { onOpenPrayer(prayer.id) },
                        isFavorite = prayer.id in state.favoriteIds,
                        onToggleFavorite = { onToggleFavorite(prayer.id) },
                        onAddToPlaylist = { onAddToPlaylist(prayer.id) },
                    )
                }
            }
        }
    }
}

/** Rótulo de topo do cartão: categoria (ou "Tradicional") e tempo de leitura. */
@Composable
private fun Prayer.overline(): String {
    val kind = category?.let { stringResource(it.label()) } ?: stringResource(Res.string.prayer_traditional_label)
    return "$kind · ${stringResource(Res.string.prayer_reading_time, readingMinutes())}"
}

@Composable
fun PrayerCard(
    prayer: Prayer,
    onClick: () -> Unit,
    isFavorite: Boolean? = null,
    onToggleFavorite: () -> Unit = {},
    onAddToPlaylist: (() -> Unit)? = null,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 16.dp, end = 4.dp)) {
            Column(Modifier.weight(1f).padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionLabel(prayer.overline())
                Text(prayer.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    prayer.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onAddToPlaylist != null) {
                AddToPlaylistButton(onAddToPlaylist)
            }
            if (isFavorite != null) {
                FavoriteButton(isFavorite, onToggleFavorite)
            }
        }
    }
}

@Composable
fun PrayerDetailRoute(
    container: AppContainer,
    prayerId: String,
    onBack: () -> Unit,
    onOpenPlans: () -> Unit,
    onAddToPlaylist: (String) -> Unit,
) {
    val viewModel = viewModel(key = "prayer-$prayerId") {
        PrayerDetailViewModel(
            prayerId,
            container.prayerRepository,
            container.favoritesRepository,
            container.entitlementStore,
            container.rewardedAds,
        )
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val narration by viewModel.narrationState.collectAsStateWithLifecycle()
    val copy = ShareCopy(stringResource(Res.string.share_invite), stringResource(Res.string.share_download))

    // Sair da oração encerra a liberação por anúncio (para ouvir de novo, novo anúncio).
    DisposableEffect(viewModel) {
        onDispose { viewModel.onLeaveScreen() }
    }

    if (narration.isOfferingAd) {
        RewardedAdOfferDialog(
            title = stringResource(Res.string.prayer_listen_offer_title),
            body = stringResource(Res.string.prayer_listen_offer_body),
            premiumHint = stringResource(Res.string.prayer_listen_premium_hint),
            isWatchingAd = narration.isWatchingAd,
            problem = narration.unlockProblem,
            onWatchAd = viewModel::watchAdToListen,
            onSeePlans = {
                viewModel.dismissListenOffer()
                onOpenPlans()
            },
            onDismiss = viewModel::dismissListenOffer,
        )
    }

    Column(Modifier.fillMaxSize()) {
        PalavraTopBar(
            title = "",
            onBack = onBack,
            actions = {
                val prayer = state.prayer
                if (prayer != null) {
                    AddToPlaylistButton { onAddToPlaylist(prayer.id) }
                    FavoriteButton(state.isFavorite, viewModel::toggleFavorite)
                    ShareButton { container.shareLauncher.shareText(container.shareTextBuilder.forPrayer(prayer, copy)) }
                }
            },
        )
        val prayer = state.prayer
        when {
            state.isLoading -> LoadingBox()
            prayer == null -> Text(stringResource(Res.string.prayer_not_found), Modifier.padding(20.dp))
            else -> Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SectionLabel(prayer.overline())
                Text(prayer.title, style = MaterialTheme.typography.headlineSmall)
                prayer.source?.let { source ->
                    Text(source, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                NarrationPlayerBar(
                    title = stringResource(Res.string.prayer_listen_title),
                    state = narration,
                    onTogglePlay = viewModel::togglePlay,
                    onCycleSpeed = viewModel::cycleSpeed,
                    onPremiumRequired = onOpenPlans,
                )
                Text(prayer.body, style = ScriptureTextStyle)
            }
        }
        if (!state.entitlements.has(Feature.AD_FREE)) {
            AdBannerPlaceholder(
                onRemoveAds = onOpenPlans,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
