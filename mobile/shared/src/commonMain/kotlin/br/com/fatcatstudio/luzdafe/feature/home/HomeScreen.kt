package br.com.fatcatstudio.luzdafe.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import br.com.fatcatstudio.luzdafe.resources.unlock_body
import br.com.fatcatstudio.luzdafe.resources.unlock_premium_hint
import br.com.fatcatstudio.luzdafe.resources.unlock_title
import br.com.fatcatstudio.luzdafe.resources.unlocked_by_ad_notice
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import br.com.fatcatstudio.luzdafe.resources.daily_word_calendar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import br.com.fatcatstudio.luzdafe.core.designsystem.AdBannerPlaceholder
import br.com.fatcatstudio.luzdafe.core.designsystem.RewardedAdOfferDialog
import br.com.fatcatstudio.luzdafe.core.designsystem.FavoriteButton
import br.com.fatcatstudio.luzdafe.core.designsystem.LoadingBox
import br.com.fatcatstudio.luzdafe.core.designsystem.ScriptureTextStyle
import br.com.fatcatstudio.luzdafe.core.designsystem.SectionCard
import br.com.fatcatstudio.luzdafe.core.designsystem.SectionLabel
import br.com.fatcatstudio.luzdafe.core.designsystem.ShareButton
import br.com.fatcatstudio.luzdafe.core.designsystem.formatLongDate
import br.com.fatcatstudio.luzdafe.core.entitlement.Feature
import br.com.fatcatstudio.luzdafe.core.share.ShareCopy
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWord
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.action_share
import br.com.fatcatstudio.luzdafe.resources.daily_word_label
import br.com.fatcatstudio.luzdafe.resources.daily_word_next
import br.com.fatcatstudio.luzdafe.resources.daily_word_prayer
import br.com.fatcatstudio.luzdafe.resources.daily_word_previous
import br.com.fatcatstudio.luzdafe.resources.daily_word_reflection
import br.com.fatcatstudio.luzdafe.resources.daily_word_today_badge
import br.com.fatcatstudio.luzdafe.resources.daily_word_unavailable
import br.com.fatcatstudio.luzdafe.resources.share_download
import br.com.fatcatstudio.luzdafe.resources.share_invite
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeRoute(container: AppContainer, onOpenPlans: () -> Unit) {
    val viewModel = viewModel {
        HomeViewModel(
            repository = container.dailyWordRepository,
            favorites = container.favoritesRepository,
            accessPolicy = container.dailyWordAccessPolicy,
            entitlementStore = container.entitlementStore,
            rewardedAds = container.rewardedAds,
            today = container.today,
        )
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val copy = ShareCopy(stringResource(Res.string.share_invite), stringResource(Res.string.share_download))
    var showCalendar by remember { mutableStateOf(false) }
    var sharing by remember { mutableStateOf<DailyWord?>(null) }

    sharing?.let { dailyWord ->
        DailyWordShareSheet(
            dailyWord = dailyWord,
            onShareImage = { image ->
                container.shareLauncher.shareImage(image, container.shareTextBuilder.forDailyWordImage(dailyWord, copy))
                sharing = null
            },
            onShareText = {
                container.shareLauncher.shareText(container.shareTextBuilder.forDailyWord(dailyWord, copy))
                sharing = null
            },
            onDismiss = { sharing = null },
        )
    }

    if (showCalendar) {
        DailyWordCalendarSheet(
            selectedDate = state.selectedDate,
            today = state.today,
            archiveStart = viewModel.archiveStart,
            isPremium = state.entitlements.has(Feature.FULL_ARCHIVE),
            accessOf = viewModel::accessOf,
            onSelect = { date ->
                showCalendar = false
                viewModel.selectDate(date)
            },
            onOpenPlans = {
                showCalendar = false
                onOpenPlans()
            },
            onDismiss = { showCalendar = false },
        )
    }

    state.pendingUnlock?.let { date ->
        RewardedAdOfferDialog(
            title = stringResource(Res.string.unlock_title),
            body = stringResource(Res.string.unlock_body, formatLongDate(date)),
            premiumHint = stringResource(Res.string.unlock_premium_hint),
            isWatchingAd = state.isWatchingAd,
            problem = state.unlockProblem,
            onWatchAd = viewModel::watchAdToUnlock,
            onSeePlans = {
                viewModel.dismissUnlockOffer()
                onOpenPlans()
            },
            onDismiss = viewModel::dismissUnlockOffer,
        )
    }

    // "Se ele sair, tem que ver de novo": ao deixar a tela, o dia liberado por anúncio deixa de valer.
    DisposableEffect(viewModel) {
        onDispose { viewModel.onLeaveScreen() }
    }

    HomeScreen(
        state = state,
        onOpenCalendar = { showCalendar = true },
        onPrevious = viewModel::showPreviousDay,
        onNext = viewModel::showNextDay,
        onToggleDailyWordFavorite = viewModel::toggleDailyWordFavorite,
        onTogglePrayerFavorite = viewModel::togglePrayerFavorite,
        onShareDailyWord = { sharing = state.dailyWord },
        onSharePrayer = {
            state.dailyWord?.let { container.shareLauncher.shareText(container.shareTextBuilder.forPrayer(it.prayer, copy)) }
        },
        onRemoveAds = onOpenPlans,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenCalendar: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleDailyWordFavorite: () -> Unit,
    onTogglePrayerFavorite: () -> Unit,
    onShareDailyWord: () -> Unit,
    onSharePrayer: () -> Unit,
    onRemoveAds: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        DateNavigator(state, onOpenCalendar, onPrevious, onNext)
        if (state.isViewingUnlockedByAd) UnlockedByAdNotice()

        val word = state.dailyWord
        when {
            state.isLoading -> LoadingBox()
            word == null -> Text(stringResource(Res.string.daily_word_unavailable))
            else -> {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            SectionLabel(stringResource(Res.string.daily_word_label))
                            Text(word.title, style = MaterialTheme.typography.headlineSmall)
                        }
                        FavoriteButton(state.isDailyWordFavorite, onToggleDailyWordFavorite)
                        ShareButton(onShareDailyWord)
                    }
                    Text("“${word.passage.text}”", style = ScriptureTextStyle)
                    Text(
                        "${word.passage.reference.label} (${word.passage.translationCode})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SectionLabel(stringResource(Res.string.daily_word_reflection))
                    Text(word.reflection, style = MaterialTheme.typography.bodyLarge)
                }

                if (!state.entitlements.has(Feature.AD_FREE)) {
                    AdBannerPlaceholder(onRemoveAds = onRemoveAds)
                }

                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            SectionLabel(stringResource(Res.string.daily_word_prayer))
                            Text(word.prayer.title, style = MaterialTheme.typography.titleLarge)
                        }
                        FavoriteButton(state.isPrayerFavorite, onTogglePrayerFavorite)
                    }
                    Text(word.prayer.body, style = ScriptureTextStyle)
                    FilledTonalButton(onClick = onSharePrayer, modifier = Modifier.align(Alignment.End)) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(Res.string.action_share))
                    }
                }
            }
        }
    }
}

@Composable
private fun DateNavigator(state: HomeUiState, onOpenCalendar: () -> Unit, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious, enabled = state.canGoToPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(Res.string.daily_word_previous))
        }
        Text(
            formatLongDate(state.selectedDate),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenCalendar).padding(vertical = 6.dp),
            textAlign = TextAlign.Center,
        )
        AssistChip(
            onClick = onOpenCalendar,
            label = {
                Text(
                    stringResource(if (state.isToday) Res.string.daily_word_today_badge else Res.string.daily_word_calendar),
                )
            },
            leadingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(18.dp)) },
        )
        IconButton(onClick = onNext, enabled = state.canGoToNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(Res.string.daily_word_next))
        }
    }
}

@Composable
private fun UnlockedByAdNotice() {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                stringResource(Res.string.unlocked_by_ad_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}
