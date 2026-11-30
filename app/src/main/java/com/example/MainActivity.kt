package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.InvestRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOutUser
import com.example.data.model.ADMIN_BOOTSTRAP_EMAIL
import com.example.data.model.UiState
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.DeepForestSurface
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCard
import com.example.ui.theme.GoldSurface
import com.example.ui.theme.InvestMoneyTheme
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.InvestViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val DASHBOARD = "dashboard"
    const val PLANS = "plans"
    const val PLANS_PATTERN = "plans?tab={tab}"
    const val CALCULATORS = "calculators"
    const val CALCULATORS_PATTERN = "calculators?tab={tab}"
    const val TRANSACTIONS = "transactions"
    const val PROFILE = "profile"
    const val REPORTS = "reports"
    const val ADMIN = "admin"
}

private data class TopNavItem(
    val route: String,
    val baseRoute: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_NAV_ITEMS = listOf(
    TopNavItem(
        route = Routes.DASHBOARD,
        baseRoute = Routes.DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_dashboard"
    ),
    TopNavItem(
        route = "${Routes.PLANS}?tab=0",
        baseRoute = Routes.PLANS,
        labelRes = R.string.nav_plans,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_plans"
    ),
    TopNavItem(
        route = "${Routes.CALCULATORS}?tab=0",
        baseRoute = Routes.CALCULATORS,
        labelRes = R.string.nav_calculators,
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_calculators"
    ),
    TopNavItem(
        route = Routes.TRANSACTIONS,
        baseRoute = Routes.TRANSACTIONS,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_transactions"
    ),
    TopNavItem(
        route = Routes.PROFILE,
        baseRoute = Routes.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            InvestMoneyTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedAppShell(user = user)
        }
    }
}

@Composable
private fun AuthenticatedAppShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val investViewModel: InvestViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                InvestViewModel(
                    repository = InvestRepository(db),
                    currentUserId = user.uid
                )
            }
        }
    )

    LaunchedEffect(user.uid) {
        investViewModel.ensureProfileExists(user)
    }

    val profileState by investViewModel.userProfileState.collectAsStateWithLifecycle()
    val plansState by investViewModel.plansState.collectAsStateWithLifecycle()
    val investmentsState by investViewModel.investmentsState.collectAsStateWithLifecycle()
    val transactionsState by investViewModel.transactionsState.collectAsStateWithLifecycle()
    val isMutating by investViewModel.isMutating.collectAsStateWithLifecycle()
    val feedbackMessage by investViewModel.feedbackMessage.collectAsStateWithLifecycle()

    val isAdmin = remember(user.email, user.isEmailVerified, profileState) {
        (user.isEmailVerified && user.email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)) ||
            ((profileState as? UiState.Success)?.data?.role == "ADMIN")
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelNav = currentRoute != Routes.REPORTS && currentRoute != Routes.ADMIN

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            investViewModel.clearFeedback()
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepForestBg)
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = DeepForestBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = EmeraldCard,
                        contentColor = ChampagneGold,
                        actionColor = LuxuryGold
                    )
                }
            },
            bottomBar = {
                if (!useRail && showTopLevelNav) {
                    NavigationBar(
                        containerColor = DeepForestSurface,
                        contentColor = WarmIvory,
                        tonalElevation = 0.dp
                    ) {
                        TOP_NAV_ITEMS.forEach { item ->
                            val selected = currentRoute?.startsWith(item.baseRoute) == true
                            val label = stringResource(item.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = GoldSurface,
                                    unselectedIconColor = SageMutedText,
                                    unselectedTextColor = SageMutedText
                                ),
                                modifier = Modifier.testTag(item.testTag)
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
                if (useRail && showTopLevelNav) {
                    NavigationRail(
                        containerColor = DeepForestSurface,
                        contentColor = WarmIvory,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        TOP_NAV_ITEMS.forEach { item ->
                            val selected = currentRoute?.startsWith(item.baseRoute) == true
                            val label = stringResource(item.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = GoldSurface,
                                    unselectedIconColor = SageMutedText,
                                    unselectedTextColor = SageMutedText
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.DASHBOARD
                    ) {
                        composable(Routes.DASHBOARD) {
                            DashboardScreen(
                                profileState = profileState,
                                investmentsState = investmentsState,
                                isAdmin = isAdmin,
                                isMutating = isMutating,
                                onNavigatePlans = { navigateTopLevel("${Routes.PLANS}?tab=0") },
                                onNavigateWeeklyOptions = { navigateTopLevel("${Routes.PLANS}?tab=1") },
                                onNavigateMonthlyCalc = { navigateTopLevel("${Routes.CALCULATORS}?tab=0") },
                                onNavigatePnlCalc = { navigateTopLevel("${Routes.CALCULATORS}?tab=1") },
                                onNavigateReports = { navController.navigate(Routes.REPORTS) },
                                onNavigateAdmin = { navController.navigate(Routes.ADMIN) },
                                onRecordWeeklyDeposit = { pos ->
                                    investViewModel.recordWeeklyDeposit(pos, pos.weeklyContributionInr)
                                },
                                onSimulateCycle = { pos ->
                                    investViewModel.simulateCycle(pos)
                                },
                                onClosePosition = { pos ->
                                    investViewModel.closePosition(pos)
                                }
                            )
                        }

                        composable(
                            route = Routes.PLANS_PATTERN,
                            arguments = listOf(
                                navArgument("tab") {
                                    type = NavType.IntType
                                    defaultValue = 0
                                }
                            )
                        ) { backStackEntry ->
                            val initialTab = backStackEntry.arguments?.getInt("tab") ?: 0
                            PlansScreen(
                                plansState = plansState,
                                initialTab = initialTab,
                                isMutating = isMutating,
                                onStartPlan = { plan, principal, weeklyAmt, months, freq ->
                                    investViewModel.startPlan(plan, principal, weeklyAmt, months, freq)
                                }
                            )
                        }

                        composable(
                            route = Routes.CALCULATORS_PATTERN,
                            arguments = listOf(
                                navArgument("tab") {
                                    type = NavType.IntType
                                    defaultValue = 0
                                }
                            )
                        ) { backStackEntry ->
                            val initialTab = backStackEntry.arguments?.getInt("tab") ?: 0
                            CalculatorsScreen(initialTab = initialTab)
                        }

                        composable(Routes.TRANSACTIONS) {
                            TransactionsScreen(
                                transactionsState = transactionsState,
                                onExplorePlans = { navigateTopLevel("${Routes.PLANS}?tab=0") }
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                profileState = profileState,
                                fallbackName = user.displayName ?: user.email?.substringBefore("@") ?: "Investor",
                                fallbackEmail = user.email ?: "",
                                fallbackPhotoUrl = user.photoUrl?.toString(),
                                isAdmin = isAdmin,
                                isMutating = isMutating,
                                onSaveProfile = { name, risk, target, reminder ->
                                    investViewModel.updateProfile(name, risk, target, reminder)
                                },
                                onOpenReports = { navController.navigate(Routes.REPORTS) },
                                onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                                onSignOut = {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )
                        }

                        composable(Routes.REPORTS) {
                            ReportsScreen(
                                investmentsState = investmentsState,
                                transactionsState = transactionsState,
                                onBack = { navController.popBackStack() },
                                onExplorePlans = {
                                    navController.popBackStack()
                                    navigateTopLevel("${Routes.PLANS}?tab=0")
                                }
                            )
                        }

                        composable(Routes.ADMIN) {
                            if (isAdmin) {
                                val adminViewModel: AdminViewModel = viewModel(
                                    key = "admin_${user.uid}",
                                    factory = viewModelFactory {
                                        initializer {
                                            val app = checkNotNull(this[APPLICATION_KEY])
                                            val db = FirebaseFirestore.getInstance(
                                                app.getString(R.string.firestore_database_id)
                                            )
                                            AdminViewModel(InvestRepository(db), user.uid)
                                        }
                                    }
                                )
                                val allUsersState by adminViewModel.allUsersState.collectAsStateWithLifecycle()
                                val allInvestmentsState by adminViewModel.allInvestmentsState.collectAsStateWithLifecycle()
                                val allTransactionsState by adminViewModel.allTransactionsState.collectAsStateWithLifecycle()
                                val adminPlansState by adminViewModel.plansState.collectAsStateWithLifecycle()
                                val adminBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()
                                val adminFeedback by adminViewModel.adminFeedback.collectAsStateWithLifecycle()

                                LaunchedEffect(adminFeedback) {
                                    val msg = adminFeedback
                                    if (msg != null) {
                                        snackbarHostState.showSnackbar(msg)
                                        adminViewModel.clearFeedback()
                                    }
                                }

                                AdminScreen(
                                    allUsersState = allUsersState,
                                    allInvestmentsState = allInvestmentsState,
                                    allTransactionsState = allTransactionsState,
                                    plansState = adminPlansState,
                                    isBusy = adminBusy,
                                    onSeedDefaultPlans = { adminViewModel.seedDefaultPlans() },
                                    onUpsertPlan = { id, name, sub, minAmt, mRate, wRate, months, type, badge, weeklySup, active ->
                                        adminViewModel.upsertPlan(
                                            id, name, sub, minAmt, mRate, wRate, months, type, badge, weeklySup, active
                                        )
                                    },
                                    onUpdateTxStatus = { txId, status, note ->
                                        adminViewModel.updateTransactionStatus(txId, status, note)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
