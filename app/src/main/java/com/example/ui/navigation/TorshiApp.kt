package com.example.ui.navigation

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.TorshiApplication
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PickleDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TipDetailScreen
import com.example.ui.screens.TipsScreen
import com.example.ui.viewmodel.DetailViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.TipDetailViewModel
import com.example.ui.viewmodel.TorshiViewModelFactory
import kotlinx.coroutines.launch

object TorshiRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_CATEGORIES = "categories"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_FAVORITES = "favorites"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_ABOUT = "about"
    const val ROUTE_TIPS = "tips"
    const val ROUTE_DETAIL = "detail/{pickleId}"
    const val ROUTE_TIP_DETAIL = "tip/{tipId}"

    fun detailRoute(pickleId: Long): String = "detail/$pickleId"
    fun tipDetailRoute(tipId: Long): String = "tip/$tipId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomNavTabs = listOf(
    BottomNavTab(
        route = TorshiRoutes.ROUTE_HOME,
        label = "خانه",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    BottomNavTab(
        route = TorshiRoutes.ROUTE_CATEGORIES,
        label = "دسته‌بندی‌ها",
        selectedIcon = Icons.Filled.Category,
        unselectedIcon = Icons.Outlined.Category,
        testTag = "nav_categories"
    ),
    BottomNavTab(
        route = TorshiRoutes.ROUTE_SEARCH,
        label = "جستجو",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_search"
    ),
    BottomNavTab(
        route = TorshiRoutes.ROUTE_FAVORITES,
        label = "علاقه‌مندی‌ها",
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_favorites"
    ),
    BottomNavTab(
        route = TorshiRoutes.ROUTE_SETTINGS,
        label = "تنظیمات",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
fun TorshiRoot(
    mainViewModel: MainViewModel,
    skipSplashForTest: Boolean = false
) {
    var showSplash by rememberSaveable { mutableStateOf(!skipSplashForTest) }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 400),
        label = "splash_transition"
    ) { isSplash ->
        if (isSplash) {
            SplashScreen(onFinished = { showSplash = false })
        } else {
            TorshiAppShell(mainViewModel = mainViewModel)
        }
    }
}

@Composable
fun TorshiAppShell(
    mainViewModel: MainViewModel
) {
    val context = LocalContext.current
    val app = context.applicationContext as TorshiApplication
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val homeState by mainViewModel.homeUiState.collectAsStateWithLifecycle()
    val searchFilter by mainViewModel.searchFilter.collectAsStateWithLifecycle()
    val searchResults by mainViewModel.searchResults.collectAsStateWithLifecycle()
    val tipsFilter by mainViewModel.tipsFilter.collectAsStateWithLifecycle()
    val filteredTips by mainViewModel.filteredTips.collectAsStateWithLifecycle()
    val favoritePickles by mainViewModel.favoritePickles.collectAsStateWithLifecycle()
    val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()

    var selectedCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var lastBackPressMs by remember { mutableLongStateOf(0L) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val topLevelRoutes = remember { bottomNavTabs.map { it.route }.toSet() }
    val showBottomOrRail = currentRoute in topLevelRoutes

    // Close drawer on Back if open
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    // Double-back-to-exit handler when on top-level tabs (except when drawer open or category drill-down open)
    val shouldInterceptBack = showBottomOrRail &&
        !drawerState.isOpen &&
        !(currentRoute == TorshiRoutes.ROUTE_CATEGORIES && selectedCategoryId != null)

    BackHandler(enabled = shouldInterceptBack) {
        if (currentRoute != TorshiRoutes.ROUTE_HOME) {
            navController.navigate(TorshiRoutes.ROUTE_HOME) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            val now = System.currentTimeMillis()
            if (now - lastBackPressMs <= 2000L) {
                (context as? Activity)?.finish()
            } else {
                lastBackPressMs = now
                Toast.makeText(
                    context,
                    context.getString(R.string.exit_back_prompt),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun navigateToTab(route: String) {
        if (route != TorshiRoutes.ROUTE_CATEGORIES) {
            selectedCategoryId = null
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showBottomOrRail,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(290.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "دنیای ترشی",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "دستورهای خوشمزه برای سفره‌های شما",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                bottomNavTabs.forEach { tab ->
                    NavigationDrawerItem(
                        label = { Text(tab.label, fontWeight = FontWeight.Medium) },
                        selected = currentRoute == tab.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (tab.route == TorshiRoutes.ROUTE_CATEGORIES) {
                                selectedCategoryId = null
                            }
                            navigateToTab(tab.route)
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == tab.route) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }

                NavigationDrawerItem(
                    label = { Text("فوت‌وفن ترشی‌گیری", fontWeight = FontWeight.Bold) },
                    selected = currentRoute == TorshiRoutes.ROUTE_TIPS,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(TorshiRoutes.ROUTE_TIPS) {
                            launchSingleTop = true
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                        .testTag("drawer_tips_item")
                )

                NavigationDrawerItem(
                    label = { Text("درباره ما", fontWeight = FontWeight.Medium) },
                    selected = currentRoute == TorshiRoutes.ROUTE_ABOUT,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(TorshiRoutes.ROUTE_ABOUT) {
                            launchSingleTop = true
                        }
                    },
                    icon = {
                        Icon(imageVector = Icons.Outlined.Info, contentDescription = null)
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showBottomOrRail && !useNavigationRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            bottomNavTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (tab.route == TorshiRoutes.ROUTE_CATEGORIES) {
                                            selectedCategoryId = null
                                        }
                                        navigateToTab(tab.route)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showBottomOrRail && useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            bottomNavTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (tab.route == TorshiRoutes.ROUTE_CATEGORIES) {
                                            selectedCategoryId = null
                                        }
                                        navigateToTab(tab.route)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                            NavigationRailItem(
                                selected = currentRoute == TorshiRoutes.ROUTE_TIPS,
                                onClick = {
                                    navController.navigate(TorshiRoutes.ROUTE_TIPS) {
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.MenuBook,
                                        contentDescription = "فوت‌وفن"
                                    )
                                },
                                label = {
                                    Text(
                                        text = "فوت‌وفن",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("rail_tips")
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = TorshiRoutes.ROUTE_HOME
                        ) {
                            composable(TorshiRoutes.ROUTE_HOME) {
                                HomeScreen(
                                    state = homeState,
                                    onSearchClick = { navigateToTab(TorshiRoutes.ROUTE_SEARCH) },
                                    onCategoryClick = { catId ->
                                        selectedCategoryId = catId
                                        navigateToTab(TorshiRoutes.ROUTE_CATEGORIES)
                                    },
                                    onSeeAllCategoriesClick = {
                                        selectedCategoryId = null
                                        navigateToTab(TorshiRoutes.ROUTE_CATEGORIES)
                                    },
                                    onPickleClick = { id ->
                                        navController.navigate(TorshiRoutes.detailRoute(id))
                                    },
                                    onToggleFavorite = { id ->
                                        mainViewModel.toggleFavorite(id)
                                    },
                                    onQuickFilterClick = { kind ->
                                        mainViewModel.clearAllFilters()
                                        if (kind == "instant") {
                                            mainViewModel.toggleInstantFilter()
                                        }
                                        navigateToTab(TorshiRoutes.ROUTE_SEARCH)
                                    },
                                    onOpenTipsClick = {
                                        navController.navigate(TorshiRoutes.ROUTE_TIPS) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onTipClick = { tipId ->
                                        navController.navigate(TorshiRoutes.tipDetailRoute(tipId))
                                    },
                                    onOpenMenuClick = {
                                        scope.launch { drawerState.open() }
                                    }
                                )
                            }

                            composable(TorshiRoutes.ROUTE_CATEGORIES) {
                                CategoriesScreen(
                                    categories = homeState.categories,
                                    allPickles = homeState.allPickles,
                                    selectedCategoryId = selectedCategoryId,
                                    favoriteIds = homeState.favoriteIds,
                                    onSelectCategory = { selectedCategoryId = it },
                                    onPickleClick = { id ->
                                        navController.navigate(TorshiRoutes.detailRoute(id))
                                    },
                                    onToggleFavorite = { id ->
                                        mainViewModel.toggleFavorite(id)
                                    }
                                )
                            }

                            composable(TorshiRoutes.ROUTE_SEARCH) {
                                SearchScreen(
                                    filter = searchFilter,
                                    categories = homeState.categories,
                                    results = searchResults,
                                    favoriteIds = homeState.favoriteIds,
                                    onQueryChange = mainViewModel::updateSearchQuery,
                                    onCategorySelected = mainViewModel::selectCategoryFilter,
                                    onToggleInstant = mainViewModel::toggleInstantFilter,
                                    onToggleNoCook = mainViewModel::toggleNoCookFilter,
                                    onToggleSpicy = mainViewModel::toggleSpicyFilter,
                                    onToggleSweetSour = mainViewModel::toggleSweetSourFilter,
                                    onToggleLocal = mainViewModel::toggleLocalFilter,
                                    onToggleEasy = mainViewModel::toggleEasyFilter,
                                    onToggleFermented = mainViewModel::toggleFermentedFilter,
                                    onClearAll = mainViewModel::clearAllFilters,
                                    onPickleClick = { id ->
                                        navController.navigate(TorshiRoutes.detailRoute(id))
                                    },
                                    onToggleFavorite = { id ->
                                        mainViewModel.toggleFavorite(id)
                                    }
                                )
                            }

                            composable(TorshiRoutes.ROUTE_FAVORITES) {
                                FavoritesScreen(
                                    favorites = favoritePickles,
                                    onPickleClick = { id ->
                                        navController.navigate(TorshiRoutes.detailRoute(id))
                                    },
                                    onToggleFavorite = { id ->
                                        mainViewModel.toggleFavorite(id)
                                    },
                                    onExploreClick = { navigateToTab(TorshiRoutes.ROUTE_HOME) }
                                )
                            }

                            composable(TorshiRoutes.ROUTE_SETTINGS) {
                                SettingsScreen(
                                    themeMode = themeMode,
                                    totalRecipesCount = homeState.allPickles.size,
                                    onThemeModeSelected = mainViewModel::setThemeMode,
                                    onAboutClick = {
                                        navController.navigate(TorshiRoutes.ROUTE_ABOUT)
                                    },
                                    onTipsClick = {
                                        navController.navigate(TorshiRoutes.ROUTE_TIPS)
                                    }
                                )
                            }

                            composable(TorshiRoutes.ROUTE_ABOUT) {
                                AboutScreen(
                                    onBackClick = { navController.popBackStack() }
                                )
                            }

                            composable(TorshiRoutes.ROUTE_TIPS) {
                                TipsScreen(
                                    filter = tipsFilter,
                                    tips = filteredTips,
                                    onQueryChange = mainViewModel::updateTipsQuery,
                                    onCategorySelected = mainViewModel::selectTipsCategory,
                                    onClearFilter = mainViewModel::clearTipsFilter,
                                    onTipClick = { tipId ->
                                        navController.navigate(TorshiRoutes.tipDetailRoute(tipId))
                                    },
                                    onBackClick = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = TorshiRoutes.ROUTE_TIP_DETAIL,
                                arguments = listOf(
                                    navArgument("tipId") { type = NavType.LongType }
                                )
                            ) { backStackEntry ->
                                val tipId = backStackEntry.arguments?.getLong("tipId") ?: 0L
                                val tipDetailViewModel: TipDetailViewModel = viewModel(
                                    key = "tip_$tipId",
                                    factory = TorshiViewModelFactory(
                                        repository = app.repository,
                                        themePreferences = app.themePreferences,
                                        itemId = tipId
                                    )
                                )
                                val tipState by tipDetailViewModel.uiState.collectAsStateWithLifecycle()
                                TipDetailScreen(
                                    state = tipState,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = TorshiRoutes.ROUTE_DETAIL,
                                arguments = listOf(
                                    navArgument("pickleId") { type = NavType.LongType }
                                )
                            ) { backStackEntry ->
                                val pickleId = backStackEntry.arguments?.getLong("pickleId") ?: 0L
                                val detailViewModel: DetailViewModel = viewModel(
                                    key = "detail_$pickleId",
                                    factory = TorshiViewModelFactory(
                                        repository = app.repository,
                                        themePreferences = app.themePreferences,
                                        itemId = pickleId
                                    )
                                )
                                val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
                                PickleDetailScreen(
                                    state = detailState,
                                    onBackClick = { navController.popBackStack() },
                                    onToggleFavorite = detailViewModel::toggleFavorite,
                                    onSetJars = detailViewModel::setTargetJars,
                                    onIncrementJars = detailViewModel::incrementJars,
                                    onDecrementJars = detailViewModel::decrementJars,
                                    onTipClick = { tipId ->
                                        navController.navigate(TorshiRoutes.tipDetailRoute(tipId))
                                    },
                                    onAllTipsClick = {
                                        navController.navigate(TorshiRoutes.ROUTE_TIPS)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
