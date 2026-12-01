package com.snovibox.astroxplore.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.snovibox.astroxplore.features.auth.ui.LoginScreen
import com.snovibox.astroxplore.features.auth.ui.SignupScreen
import com.snovibox.astroxplore.features.feed.ui.FeedScreen
import com.snovibox.astroxplore.features.feed.ui.PaperDetailsScreen
import com.snovibox.astroxplore.features.groups.ui.GroupDetailsScreen
import com.snovibox.astroxplore.features.groups.ui.GroupsScreen
import com.snovibox.astroxplore.features.library.ui.LibraryScreen
import com.snovibox.astroxplore.features.library.ui.PdfViewerScreen
import com.snovibox.astroxplore.features.onboarding.ui.AppTourScreen
import com.snovibox.astroxplore.features.onboarding.ui.OnboardingScreen
import com.snovibox.astroxplore.features.profile.ui.EditProfileScreen
import com.snovibox.astroxplore.features.profile.ui.InterestsScreen
import com.snovibox.astroxplore.features.profile.ui.ProfileScreen
import com.snovibox.astroxplore.core.ui.animation.astroMotion
import com.snovibox.astroxplore.features.search.ui.ExploreScreen
import io.github.jan.supabase.auth.status.SessionStatus

// Navigation transitions use MaterialTheme.motionScheme spatial and effects spring specs.

private fun isTopLevelTab(destination: NavDestination): Boolean =
    destination.hasRoute<Screen.Feed>() ||
        destination.hasRoute<Screen.Groups>() ||
        destination.hasRoute<Screen.Explore>() ||
        destination.hasRoute<Screen.Library>() ||
        destination.hasRoute<Screen.Profile>()

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    isTopLevelTab(initialState.destination) && isTopLevelTab(targetState.destination)

private fun NavDestination.isInMainGraph(): Boolean =
    hierarchy.any { it.hasRoute<Screen.MainGraph>() }

private fun NavDestination.isInAuthGraph(): Boolean =
    hierarchy.any { it.hasRoute<Screen.AuthGraph>() }

private fun NavDestination.isInOnboardingGraph(): Boolean =
    hierarchy.any { it.hasRoute<Screen.OnboardingGraph>() }

@Composable
fun RootNavHost(
    navController: NavHostController,
    startDestination: Screen,
    sessionStatus: SessionStatus,
    onCompleteAppTour: () -> Unit = {},
    onScrollToTop: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.astroMotion
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomNav = currentDestination?.let(::isTopLevelTab) == true

    LaunchedEffect(sessionStatus, currentDestination) {
        if (sessionStatus is SessionStatus.NotAuthenticated &&
            currentDestination != null &&
            !currentDestination.isInAuthGraph() &&
            !currentDestination.hasRoute<Screen.AppTour>()
        ) {
            navController.navigate(Screen.AuthGraph) {
                when {
                    currentDestination.isInMainGraph() ->
                        popUpTo<Screen.MainGraph> { inclusive = true }
                    currentDestination.isInOnboardingGraph() ->
                        popUpTo<Screen.OnboardingGraph> { inclusive = true }
                }
                launchSingleTop = true
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpandedScreen = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (showBottomNav && isExpandedScreen) {
                AppNavigationRail(
                    navController = navController,
                    onScrollToTop = onScrollToTop
                )
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    if (showBottomNav && !isExpandedScreen) {
                        BottomNavigationBar(
                            navController = navController,
                            onScrollToTop = onScrollToTop
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            enterTransition = {
                if (isTabSwitch()) {
                    fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
                        scaleIn(initialScale = 0.96f, animationSpec = motionScheme.defaultSpatialSpec())
                } else {
                    slideInHorizontally(
                        initialOffsetX = { (it * 0.35f).toInt() },
                        animationSpec = motionScheme.defaultSpatialSpec()
                    ) + fadeIn(animationSpec = motionScheme.defaultEffectsSpec())
                }
            },
            exitTransition = {
                if (isTabSwitch()) {
                    fadeOut(animationSpec = motionScheme.fastEffectsSpec())
                } else {
                    slideOutHorizontally(
                        targetOffsetX = { -(it * 0.25f).toInt() },
                        animationSpec = motionScheme.defaultSpatialSpec()
                    ) + fadeOut(animationSpec = motionScheme.fastEffectsSpec())
                }
            },
            popEnterTransition = {
                if (isTabSwitch()) {
                    fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
                        scaleIn(initialScale = 0.96f, animationSpec = motionScheme.defaultSpatialSpec())
                } else {
                    slideInHorizontally(
                        initialOffsetX = { -(it * 0.25f).toInt() },
                        animationSpec = motionScheme.defaultSpatialSpec()
                    ) + fadeIn(animationSpec = motionScheme.defaultEffectsSpec())
                }
            },
            popExitTransition = {
                if (isTabSwitch()) {
                    fadeOut(animationSpec = motionScheme.fastEffectsSpec())
                } else {
                    slideOutHorizontally(
                        targetOffsetX = { (it * 0.35f).toInt() },
                        animationSpec = motionScheme.defaultSpatialSpec()
                    ) + fadeOut(animationSpec = motionScheme.fastEffectsSpec())
                }
            }
        ) {
            composable<Screen.AppTour> {
                AppTourScreen(
                    onGetStarted = {
                        onCompleteAppTour()
                        navController.navigate(Screen.Signup) {
                            popUpTo<Screen.AppTour> { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onSignIn = {
                        onCompleteAppTour()
                        navController.navigate(Screen.Login) {
                            popUpTo<Screen.AppTour> { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            navigation<Screen.AuthGraph>(startDestination = Screen.Login) {
                composable<Screen.Login> {
                    LoginScreen(
                        onLoginSuccess = { isOnboarded ->
                            if (isOnboarded) {
                                navController.navigate(Screen.MainGraph) {
                                    popUpTo<Screen.AuthGraph> { inclusive = true }
                                    launchSingleTop = true
                                }
                            } else {
                                navController.navigate(Screen.OnboardingGraph) {
                                    popUpTo<Screen.AuthGraph> { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onNavigateToSignup = { navController.navigate(Screen.Signup) },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable<Screen.Signup> {
                    SignupScreen(
                        onSignupSuccess = {
                            navController.navigate(Screen.OnboardingGraph) {
                                popUpTo<Screen.AuthGraph> { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToLogin = { navController.popBackStack() }
                    )
                }
            }

            navigation<Screen.OnboardingGraph>(startDestination = Screen.Onboarding) {
                composable<Screen.Onboarding> {
                    OnboardingScreen(onOnboardingComplete = {
                        navController.navigate(Screen.MainGraph) {
                            popUpTo<Screen.OnboardingGraph> { inclusive = true }
                            launchSingleTop = true
                        }
                    })
                }
            }

            navigation<Screen.MainGraph>(startDestination = Screen.Feed) {
                composable<Screen.Feed> {
                    FeedScreen(
                        onSearchClick = {
                            navController.navigate(Screen.Explore(autofocus = true)) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onPaperClick = { bibcode -> navController.navigate(Screen.PaperDetails(bibcode)) },
                        onLibraryClick = {
                            navController.navigate(Screen.Library) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onProfileClick = {
                            navController.navigate(Screen.Profile) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable<Screen.Groups> {
                    GroupsScreen(
                        onGroupClick = { groupId -> navController.navigate(Screen.GroupDetails(groupId)) },
                        onLibraryClick = {
                            navController.navigate(Screen.Library) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable<Screen.GroupDetails> { backStackEntry ->
                    val details = backStackEntry.toRoute<Screen.GroupDetails>()
                    GroupDetailsScreen(
                        groupId = details.groupId,
                        onNavigateBack = { navController.popBackStack() },
                        onPaperClick = { bibcode -> navController.navigate(Screen.PaperDetails(bibcode)) }
                    )
                }

                composable<Screen.Explore> { backStackEntry ->
                    val route = backStackEntry.toRoute<Screen.Explore>()
                    ExploreScreen(
                        autofocus = route.autofocus,
                        onPaperClick = { bibcode -> navController.navigate(Screen.PaperDetails(bibcode)) },
                        onLibraryClick = {
                            navController.navigate(Screen.Library) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable<Screen.Library> {
                    LibraryScreen(
                        onPaperClick = { bibcode -> navController.navigate(Screen.PaperDetails(bibcode)) },
                        onExploreClick = {
                            navController.navigate(Screen.Explore()) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable<Screen.Profile> {
                    ProfileScreen(
                        onNavigateToInterests = { navController.navigate(Screen.Interests) },
                        onNavigateToEditProfile = { navController.navigate(Screen.EditProfile) }
                    )
                }

                composable<Screen.Interests> {
                    InterestsScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onPreferencesUpdated = { navController.popBackStack() }
                    )
                }

                composable<Screen.EditProfile> {
                    EditProfileScreen(onNavigateBack = { navController.popBackStack() })
                }

                composable<Screen.PaperDetails> { backStackEntry ->
                    val details = backStackEntry.toRoute<Screen.PaperDetails>()
                    PaperDetailsScreen(
                        bibcode = details.bibcode,
                        onNavigateBack = { navController.popBackStack() },
                        onReadPdfClick = { bibcode, filePath, title ->
                            navController.navigate(Screen.PdfViewer(bibcode, filePath, title))
                        }
                    )
                }

                composable<Screen.PdfViewer> { backStackEntry ->
                    val args = backStackEntry.toRoute<Screen.PdfViewer>()
                    PdfViewerScreen(
                        paperTitle = args.paperTitle,
                        pdfFilePath = args.pdfFilePath,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
}
}

/**
 * Bottom Navigation Bar Component
 */
@Composable
fun BottomNavigationBar(
    navController: NavController,
    onScrollToTop: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val motionScheme = MaterialTheme.astroMotion

    val items = listOf(
        NavBarItem("feed", "Feed", Icons.Filled.Newspaper, Icons.Outlined.Newspaper),
        NavBarItem("groups", "Clubs", Icons.Filled.Groups, Icons.Outlined.Groups),
        NavBarItem("explore", "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
        NavBarItem("library", "Library", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
        NavBarItem("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
    )

    val currentTab = when {
        currentDestination?.hasRoute<Screen.Feed>() == true -> "feed"
        currentDestination?.hasRoute<Screen.Groups>() == true -> "groups"
        currentDestination?.hasRoute<Screen.Explore>() == true -> "explore"
        currentDestination?.hasRoute<Screen.Library>() == true -> "library"
        currentDestination?.hasRoute<Screen.Profile>() == true -> "profile"
        else -> "feed"
    }

    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { item ->
            val isSelected = currentTab == item.route
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.1f else 1f,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "nav_icon_scale_${item.route}"
            )
            NavigationBarItem(
                modifier = Modifier.testTag("nav_tab_${item.route}"),
                icon = {
                    AnimatedContent(
                        targetState = isSelected,
                        transitionSpec = {
                            (fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
                                scaleIn(initialScale = 0.82f, animationSpec = motionScheme.fastSpatialSpec()))
                                .togetherWith(
                                    fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
                                        scaleOut(targetScale = 0.88f, animationSpec = motionScheme.fastEffectsSpec())
                                )
                        },
                        label = "icon_transition_${item.route}"
                    ) { selected ->
                        Icon(
                            imageVector = if (selected) item.filledIcon else item.outlinedIcon,
                            contentDescription = item.label,
                            modifier = Modifier.scale(iconScale)
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                selected = isSelected,
                onClick = {
                    if (isSelected) {
                        if (item.route == "feed") {
                            onScrollToTop()
                        }
                    } else {
                        val tabOptions: NavOptionsBuilder.() -> Unit = {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                                inclusive = false
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        when (item.route) {
                            "feed" -> navController.navigate(Screen.Feed, tabOptions)
                            "groups" -> navController.navigate(Screen.Groups, tabOptions)
                            "explore" -> navController.navigate(Screen.Explore(), tabOptions)
                            "library" -> navController.navigate(Screen.Library, tabOptions)
                            "profile" -> navController.navigate(Screen.Profile, tabOptions)
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

// Nav bar item data class
data class NavBarItem(
    val route: String,
    val label: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector
)

/**
 * Tablet & Foldable Side Navigation Rail Component
 */
@Composable
fun AppNavigationRail(
    navController: NavController,
    onScrollToTop: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val motionScheme = MaterialTheme.astroMotion

    val items = listOf(
        NavBarItem("feed", "Feed", Icons.Filled.Newspaper, Icons.Outlined.Newspaper),
        NavBarItem("groups", "Clubs", Icons.Filled.Groups, Icons.Outlined.Groups),
        NavBarItem("explore", "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
        NavBarItem("library", "Library", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
        NavBarItem("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
    )

    val currentTab = when {
        currentDestination?.hasRoute<Screen.Feed>() == true -> "feed"
        currentDestination?.hasRoute<Screen.Groups>() == true -> "groups"
        currentDestination?.hasRoute<Screen.Explore>() == true -> "explore"
        currentDestination?.hasRoute<Screen.Library>() == true -> "library"
        currentDestination?.hasRoute<Screen.Profile>() == true -> "profile"
        else -> "feed"
    }

    NavigationRail(
        modifier = modifier.windowInsetsPadding(WindowInsets.statusBars),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        header = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Newspaper,
                        contentDescription = "AstroXplore",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    ) {
        items.forEach { item ->
            val isSelected = currentTab == item.route
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.1f else 1f,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "rail_icon_scale_${item.route}"
            )
            NavigationRailItem(
                modifier = Modifier.testTag("rail_tab_${item.route}"),
                selected = isSelected,
                onClick = {
                    if (isSelected) {
                        if (item.route == "feed") {
                            onScrollToTop()
                        }
                    } else {
                        val tabOptions: NavOptionsBuilder.() -> Unit = {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                                inclusive = false
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        when (item.route) {
                            "feed" -> navController.navigate(Screen.Feed, tabOptions)
                            "groups" -> navController.navigate(Screen.Groups, tabOptions)
                            "explore" -> navController.navigate(Screen.Explore(), tabOptions)
                            "library" -> navController.navigate(Screen.Library, tabOptions)
                            "profile" -> navController.navigate(Screen.Profile, tabOptions)
                        }
                    }
                },
                icon = {
                    AnimatedContent(
                        targetState = isSelected,
                        transitionSpec = {
                            (fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
                                scaleIn(initialScale = 0.82f, animationSpec = motionScheme.fastSpatialSpec()))
                                .togetherWith(fadeOut(animationSpec = motionScheme.fastEffectsSpec()))
                        },
                        label = "rail_icon_${item.route}"
                    ) { selected ->
                        Icon(
                            imageVector = if (selected) item.filledIcon else item.outlinedIcon,
                            contentDescription = item.label,
                            modifier = Modifier.scale(iconScale)
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}