package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.MatchCelebrationOverlay
import com.example.ui.components.PaywallSheet
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.PastureScreen
import com.example.ui.screens.ProfileScreen

const val ROUTE_PASTURE = "pasture"
const val ROUTE_MATCHES = "matches"
const val ROUTE_PROFILE = "profile"
const val ROUTE_CHAT = "chat/{horseId}"

private data class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelTabs = listOf(
    TopLevelTab(
        route = ROUTE_PASTURE,
        labelRes = R.string.nav_pasture,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_pasture"
    ),
    TopLevelTab(
        route = ROUTE_MATCHES,
        labelRes = R.string.nav_matches,
        selectedIcon = Icons.Rounded.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_matches"
    ),
    TopLevelTab(
        route = ROUTE_PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.PersonOutline,
        testTag = "nav_profile"
    )
)

@Composable
fun NeighApp(
    viewModel: NeighViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_PASTURE

    val pastureState by viewModel.pastureUiState.collectAsStateWithLifecycle()
    val matchThreads by viewModel.matchThreads.collectAsStateWithLifecycle()
    val userHorse by viewModel.userHorse.collectAsStateWithLifecycle()
    val pastureStats by viewModel.pastureStats.collectAsStateWithLifecycle()
    val matchCelebration by viewModel.matchCelebration.collectAsStateWithLifecycle()
    val typingHorseIds by viewModel.typingHorseIds.collectAsStateWithLifecycle()
    val toastEvent by viewModel.toastEvent.collectAsStateWithLifecycle()
    val showPaywall by viewModel.showPaywall.collectAsStateWithLifecycle()
    val paywallReason by viewModel.paywallReason.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastEvent) {
        val msg = toastEvent
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val isTopLevelRoute = currentRoute in listOf(ROUTE_PASTURE, ROUTE_MATCHES, ROUTE_PROFILE)

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 840.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        matchCount = matchThreads.size
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = if (isTopLevelRoute) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail && isTopLevelRoute) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 3.dp
                            ) {
                                topLevelTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = {
                                            TabIconWithBadge(
                                                tab = tab,
                                                selected = selected,
                                                matchCount = matchThreads.size
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(tab.labelRes),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_PASTURE,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(ROUTE_PASTURE) {
                            PastureScreen(
                                uiState = pastureState,
                                onSwipeHorse = viewModel::onHorseSwiped,
                                onRewind = viewModel::rewindLastSwipe,
                                onOpenPaywall = viewModel::openPaywall,
                                onSelectVibe = viewModel::selectVibe,
                                onUpdateMaxDistance = viewModel::updateMaxDistance,
                                onClearFilters = viewModel::clearFilters,
                                onResetPasture = viewModel::resetPasture
                            )
                        }

                        composable(ROUTE_MATCHES) {
                            MatchesScreen(
                                matchThreads = matchThreads,
                                subscriptionTier = userHorse.subscriptionTier,
                                onOpenChat = { horseId ->
                                    navController.navigate("chat/$horseId")
                                },
                                onGoToPasture = { navigateTopLevel(ROUTE_PASTURE) }
                            )
                        }

                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                userHorse = userHorse,
                                stats = pastureStats,
                                onOpenPaywall = { viewModel.openPaywall(null) },
                                onSaveProfile = viewModel::updateUserHorse,
                                onUpdateMaxDistance = viewModel::updateMaxDistance,
                                onResetPasture = viewModel::resetPasture
                            )
                        }

                        composable(
                            route = ROUTE_CHAT,
                            arguments = listOf(navArgument("horseId") { type = NavType.StringType })
                        ) { entry ->
                            val horseId = entry.arguments?.getString("horseId").orEmpty()
                            val horseFlow = remember(horseId) { viewModel.observeHorse(horseId) }
                            val messagesFlow = remember(horseId) { viewModel.observeMessages(horseId) }
                            val horse by horseFlow.collectAsStateWithLifecycle(initialValue = null)
                            val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                            ChatScreen(
                                horse = horse,
                                messages = messages,
                                subscriptionTier = userHorse.subscriptionTier,
                                isHorseTyping = horseId in typingHorseIds,
                                onEnsureStarted = viewModel::ensureChatStarted,
                                onSendMessage = viewModel::sendChatMessage,
                                onGiftCarrot = viewModel::giftCarrotInChat,
                                onUnmatch = viewModel::unmatchHorse,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Match Celebration Overlay
        AnimatedVisibility(
            visible = matchCelebration != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            matchCelebration?.let { celebration ->
                MatchCelebrationOverlay(
                    celebration = celebration,
                    userHorse = userHorse,
                    onSendWhinny = {
                        viewModel.dismissMatchCelebration()
                        navController.navigate("chat/${celebration.horse.id}")
                    },
                    onKeepGrazing = {
                        viewModel.dismissMatchCelebration()
                    }
                )
            }
        }

        // Fake Haybucks Monetization Paywall Sheet
        if (showPaywall) {
            PaywallSheet(
                currentTier = userHorse.subscriptionTier,
                reasonBanner = paywallReason,
                onSelectTier = viewModel::activateTier,
                onDismiss = viewModel::dismissPaywall
            )
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: TopLevelTab,
    selected: Boolean,
    matchCount: Int
) {
    val iconVector = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab.route == ROUTE_MATCHES && matchCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(text = matchCount.toString())
                }
            }
        ) {
            Icon(imageVector = iconVector, contentDescription = null)
        }
    } else {
        Icon(imageVector = iconVector, contentDescription = null)
    }
}
