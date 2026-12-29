package br.com.fatcatstudio.luzdafe.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.fatcatstudio.luzdafe.feature.narration.NarrationRoute
import br.com.fatcatstudio.luzdafe.resources.nav_listen
import br.com.fatcatstudio.luzdafe.resources.nav_listen_description
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.fatcatstudio.luzdafe.core.designsystem.PalavraTheme
import br.com.fatcatstudio.luzdafe.core.platform.NotificationPermission
import br.com.fatcatstudio.luzdafe.feature.onboarding.OnboardingRoute
import androidx.compose.foundation.layout.fillMaxSize
import br.com.fatcatstudio.luzdafe.feature.favorites.presentation.FavoritesRoute
import br.com.fatcatstudio.luzdafe.feature.home.HomeRoute
import br.com.fatcatstudio.luzdafe.feature.playlists.presentation.AddToPlaylistSheet
import br.com.fatcatstudio.luzdafe.feature.playlists.presentation.PlaylistReadingRoute
import br.com.fatcatstudio.luzdafe.feature.playlists.presentation.PlaylistRoute
import br.com.fatcatstudio.luzdafe.feature.prayer.presentation.PrayerDetailRoute
import br.com.fatcatstudio.luzdafe.feature.prayer.presentation.PrayersRoute
import br.com.fatcatstudio.luzdafe.feature.premium.PlansRoute
import br.com.fatcatstudio.luzdafe.feature.settings.ProfileRoute
import br.com.fatcatstudio.luzdafe.prototype.PrototypeVideoAdOverlay
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.nav_favorites
import br.com.fatcatstudio.luzdafe.resources.nav_prayers
import br.com.fatcatstudio.luzdafe.resources.nav_profile
import br.com.fatcatstudio.luzdafe.resources.nav_today
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private object Routes {
    const val HOME = "home"
    const val PRAYERS = "prayers"
    const val PRAYER_DETAIL = "prayers/{id}"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val PLANS = "plans"
    const val LISTEN = "listen"
    const val PLAYLIST = "playlists/{id}"
    const val PLAYLIST_READING = "playlists/{id}/read"

    fun prayerDetail(id: String) = "prayers/$id"
    fun playlist(id: String) = "playlists/$id"
    fun playlistReading(id: String) = "playlists/$id/read"
}

private enum class TopLevelDestination(val route: String, val label: StringResource, val icon: ImageVector) {
    TODAY(Routes.HOME, Res.string.nav_today, Icons.Filled.Home),
    PRAYERS(Routes.PRAYERS, Res.string.nav_prayers, Icons.AutoMirrored.Filled.List),

    /** Botão central em destaque: Palavra do Dia narrada (ADR-010). */
    LISTEN(Routes.LISTEN, Res.string.nav_listen, Icons.Filled.PlayArrow),
    FAVORITES(Routes.FAVORITES, Res.string.nav_favorites, Icons.Filled.Favorite),
    PROFILE(Routes.PROFILE, Res.string.nav_profile, Icons.Filled.Person),
}

@Composable
fun App(container: AppContainer, notificationPermission: NotificationPermission) {
    PalavraTheme {
        val preferences by container.preferencesStore.preferences.collectAsStateWithLifecycle()
        val current = preferences
        when {
            // Lendo as preferências do disco (instantes): fundo liso, sem piscar o onboarding.
            current == null -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            !current.onboardingCompleted -> OnboardingRoute(container.preferencesStore, notificationPermission)
            else -> MainApp(container, notificationPermission)
        }
    }
}

@Composable
private fun MainApp(container: AppContainer, notificationPermission: NotificationPermission) {
    run {
        val navController = rememberNavController()
        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
        val topLevel = TopLevelDestination.entries.firstOrNull { it.route == currentRoute }
        val session by container.sessionStore.session.collectAsStateWithLifecycle()
        val entitlements by container.entitlementStore.entitlements.collectAsStateWithLifecycle()
        val videoAd by container.prototypeVideoAds.showing.collectAsStateWithLifecycle()
        val openPrayer: (String) -> Unit = { id -> navController.navigate(Routes.prayerDetail(id)) }

        // Painel único "Salvar em playlist", aberto de qualquer tela pelo ícone ao lado do coração.
        var addToPlaylistPrayerId by remember { mutableStateOf<String?>(null) }
        val addToPlaylist: (String) -> Unit = { id -> addToPlaylistPrayerId = id }
        addToPlaylistPrayerId?.let { prayerId ->
            AddToPlaylistSheet(prayerId, container.playlistRepository, onDismiss = { addToPlaylistPrayerId = null })
        }

        // Intersticial ao SAIR de uma oração (voltar para a lista): ponto natural de pausa, sem
        // interromper quem vai rezar. Frequência e exceções em InterstitialAdPolicy.
        var previousRoute by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(currentRoute) {
            val leftPrayer = previousRoute == Routes.PRAYER_DETAIL
            previousRoute = currentRoute
            if (leftPrayer && currentRoute in setOf(Routes.PRAYERS, Routes.FAVORITES, Routes.PLAYLIST)) {
                container.interstitialAdCoordinator.afterContentViewed()
            }
        }

        videoAd?.let { kind ->
            PrototypeVideoAdOverlay(kind, onClose = container.prototypeVideoAds::close)
        }

        Scaffold(
            topBar = {
                // A tela de ouvir é imersiva: sem cabeçalho.
                if (topLevel != null && topLevel != TopLevelDestination.LISTEN) {
                    AppHeader(
                        session = session,
                        plan = entitlements.plan,
                        onOpenPlans = { navController.navigate(Routes.PLANS) },
                        onOpenProfile = { navController.navigateToTopLevel(Routes.PROFILE) },
                    )
                }
            },
            bottomBar = {
                if (topLevel != null) {
                    AppBottomBar(current = topLevel, onNavigate = { navController.navigateToTopLevel(it.route) })
                }
            },
        ) { padding ->
            NavHost(navController, startDestination = Routes.HOME, modifier = Modifier.padding(padding)) {
                composable(Routes.HOME) {
                    HomeRoute(container, onOpenPlans = { navController.navigate(Routes.PLANS) })
                }
                composable(Routes.LISTEN) {
                    NarrationRoute(container, onOpenPlans = { navController.navigate(Routes.PLANS) })
                }
                composable(Routes.PRAYERS) {
                    PrayersRoute(container, onOpenPrayer = openPrayer, onAddToPlaylist = addToPlaylist)
                }
                composable(
                    Routes.PRAYER_DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.savedStateHandle.get<String>("id").orEmpty()
                    PrayerDetailRoute(
                        container,
                        prayerId = id,
                        onBack = { navController.popBackStack() },
                        onOpenPlans = { navController.navigate(Routes.PLANS) },
                        onAddToPlaylist = addToPlaylist,
                    )
                }
                composable(Routes.FAVORITES) {
                    FavoritesRoute(
                        container,
                        onOpenPrayer = openPrayer,
                        onSignIn = { navController.navigateToTopLevel(Routes.PROFILE) },
                        onAddToPlaylist = addToPlaylist,
                        onOpenPlaylist = { navController.navigate(Routes.playlist(it)) },
                    )
                }
                composable(Routes.PLAYLIST, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val id = entry.savedStateHandle.get<String>("id").orEmpty()
                    PlaylistRoute(
                        container,
                        playlistId = id,
                        onBack = { navController.popBackStack() },
                        onOpenPrayer = openPrayer,
                        onRead = { navController.navigate(Routes.playlistReading(id)) },
                        onOpenPlans = { navController.navigate(Routes.PLANS) },
                    )
                }
                composable(Routes.PLAYLIST_READING, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val id = entry.savedStateHandle.get<String>("id").orEmpty()
                    PlaylistReadingRoute(
                        container,
                        playlistId = id,
                        onBack = { navController.popBackStack() },
                        onOpenPlans = { navController.navigate(Routes.PLANS) },
                    )
                }
                composable(Routes.PROFILE) {
                    ProfileRoute(container, notificationPermission, onOpenPlans = { navController.navigate(Routes.PLANS) })
                }
                composable(Routes.PLANS) {
                    PlansRoute(container, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

@Composable
private fun AppBottomBar(current: TopLevelDestination, onNavigate: (TopLevelDestination) -> Unit) {
    Box(contentAlignment = Alignment.TopCenter) {
        NavigationBar {
            TopLevelDestination.entries.forEach { destination ->
                if (destination == TopLevelDestination.LISTEN) {
                    // Espaço reservado; o botão circular é desenhado por cima, saindo da barra.
                    Box(Modifier.weight(1f))
                } else {
                    NavigationBarItem(
                        selected = destination == current,
                        onClick = { onNavigate(destination) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(stringResource(destination.label)) },
                    )
                }
            }
        }
        ListenNavButton(
            selected = current == TopLevelDestination.LISTEN,
            onClick = { onNavigate(TopLevelDestination.LISTEN) },
            modifier = Modifier.offset(y = (-22).dp),
        )
    }
}

@Composable
private fun ListenNavButton(selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(Res.string.nav_listen_description)
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick, role = Role.Tab)
            .semantics { contentDescription = description }
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(68.dp)
                .shadow(if (selected) 14.dp else 8.dp, CircleShape)
                .background(Brush.linearGradient(listOf(colors.primary, Color(0xFF4B3F6B), colors.secondary)), CircleShape)
                .border(3.dp, if (selected) colors.secondary else colors.surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(Res.string.nav_listen),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) colors.secondary else colors.primary,
            maxLines = 1,
        )
    }
}

private fun NavHostController.navigateToTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().route ?: Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
