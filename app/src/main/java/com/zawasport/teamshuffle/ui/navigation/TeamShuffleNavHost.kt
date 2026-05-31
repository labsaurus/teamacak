package com.zawasport.teamshuffle.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zawasport.teamshuffle.ui.screens.history.HistoryScreen
import com.zawasport.teamshuffle.ui.screens.home.HomeScreen
import com.zawasport.teamshuffle.ui.screens.players.PlayerManagementScreen
import com.zawasport.teamshuffle.ui.screens.settings.SettingsScreen
import com.zawasport.teamshuffle.ui.screens.teams.TeamResultScreen
import com.zawasport.teamshuffle.ui.viewmodel.HomeViewModel
import com.zawasport.teamshuffle.ui.viewmodel.PlayerViewModel

@Composable
fun TeamShuffleNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val playerViewModel: PlayerViewModel = hiltViewModel()
    val players by playerViewModel.players.collectAsStateWithLifecycle()

    val homeViewModel: HomeViewModel = hiltViewModel()

    fun navigateToTab(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            popUpTo(Screen.Home.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
            ) {
                bottomNavItems.forEach { item ->
                    val selected = when (item.screen.route) {
                        Screen.Home.route -> currentRoute == Screen.Home.route || currentRoute == Screen.TeamResult.route
                        else -> currentRoute == item.screen.route
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateToTab(item.screen.route) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(tween(300)) + slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    tween(300),
                )
            },
            exitTransition = {
                fadeOut(tween(300)) + slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    tween(300),
                )
            },
            popEnterTransition = {
                fadeIn(tween(300)) + slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    tween(300),
                )
            },
            popExitTransition = {
                fadeOut(tween(300)) + slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    tween(300),
                )
            },
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    players = players,
                    onNavigateToPlayers = {
                        navController.navigate(Screen.Players.route)
                    },
                    onNavigateToTeamResult = {
                        navController.navigate(Screen.TeamResult.route)
                    },
                    viewModel = homeViewModel,
                )
            }

            composable(Screen.Players.route) {
                PlayerManagementScreen(viewModel = playerViewModel)
            }

            composable(Screen.TeamResult.route) {
                TeamResultScreen(
                    players = players,
                    onNavigateBack = { navController.popBackStack() },
                    homeViewModel = homeViewModel,
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onOpenSession = { session ->
                        homeViewModel.setTeamResult(session.teamResult)
                        navController.navigate(Screen.TeamResult.route)
                    },
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen()
            }
        }
    }
}
