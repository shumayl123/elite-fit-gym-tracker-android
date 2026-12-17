package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.authStateFlow
import com.example.auth.getFirebaseConfigIssue
import com.example.auth.isFirebaseConfigured
import com.example.data.repository.EliteFitRepository
import com.example.ui.components.WorkoutToolsDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteFitTheme
import com.example.ui.theme.EliteWhite
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.SlateWhite
import com.example.ui.viewmodel.EliteFitViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private sealed class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : BottomNavTab("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    data object Workouts : BottomNavTab("workouts", "Workouts", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter)
    data object Progress : BottomNavTab("progress", "Progress", Icons.Filled.Analytics, Icons.Outlined.Analytics)
    data object Nutrition : BottomNavTab("nutrition", "Nutrition", Icons.Filled.Restaurant, Icons.Outlined.Restaurant)
    data object Profile : BottomNavTab("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

private val navTabs = listOf(
    BottomNavTab.Home,
    BottomNavTab.Workouts,
    BottomNavTab.Progress,
    BottomNavTab.Nutrition,
    BottomNavTab.Profile
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EliteFitTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val firebaseConfigured = remember(context) { isFirebaseConfigured(context) }
    val configIssue = remember(context) { getFirebaseConfigIssue(context) }

    if (!firebaseConfigured) {
        AuthScreen(
            onAuthSuccess = {},
            isFirebaseConfigured = false,
            firebaseConfigIssue = configIssue
        )
        return
    }

    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(
            onAuthSuccess = { /* AuthStateListener transitions automatically */ },
            isFirebaseConfigured = true,
            firebaseConfigIssue = configIssue
        )
    } else {
        key(user.uid) {
            EliteFitMainShell(currentUserId = user.uid)
        }
    }
}

@Composable
fun EliteFitMainShell(currentUserId: String) {
    val viewModel: EliteFitViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                EliteFitViewModel(EliteFitRepository(db), currentUserId)
            }
        }
    )

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val snackbarHostState = remember { SnackbarHostState() }
    var showToolsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = NavyPrimaryBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = NavyAbyss,
                        contentColor = EliteWhite,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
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
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrightGold,
                                    selectedTextColor = BrightGold,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = SlateWhite,
                                    unselectedTextColor = SlateWhite
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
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
                if (useRail) {
                    NavigationRail(
                        containerColor = NavyAbyss,
                        contentColor = EliteWhite
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrightGold,
                                    selectedTextColor = BrightGold,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = SlateWhite,
                                    unselectedTextColor = SlateWhite
                                ),
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = BottomNavTab.Home.route,
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxSize()
                    ) {
                        composable(BottomNavTab.Home.route) {
                            HomeDashboardScreen(
                                viewModel = viewModel,
                                onOpenWorkoutsTab = { navigateToTab(BottomNavTab.Workouts.route) },
                                onOpenProgressTab = { navigateToTab(BottomNavTab.Progress.route) },
                                onOpenNutritionTab = { navigateToTab(BottomNavTab.Nutrition.route) },
                                onOpenToolsDialog = { showToolsDialog = true }
                            )
                        }
                        composable(BottomNavTab.Workouts.route) {
                            WorkoutsScreen(
                                viewModel = viewModel,
                                onOpenToolsDialog = { showToolsDialog = true }
                            )
                        }
                        composable(BottomNavTab.Progress.route) {
                            ProgressScreen(viewModel = viewModel)
                        }
                        composable(BottomNavTab.Nutrition.route) {
                            NutritionScreen(viewModel = viewModel)
                        }
                        composable(BottomNavTab.Profile.route) {
                            ProfileSettingsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    if (showToolsDialog) {
        WorkoutToolsDialog(
            timerHolder = viewModel.timerHolder,
            onDismiss = { showToolsDialog = false }
        )
    }
}
