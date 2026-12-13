package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.AppConstants
import com.example.data.Random6Repository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.ui.components.NeonCard
import com.example.ui.screens.AdminAnnouncementsScreen
import com.example.ui.screens.AdminArisanScreen
import com.example.ui.screens.AdminAuditLogsScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminDepositsScreen
import com.example.ui.screens.AdminPlayersScreen
import com.example.ui.screens.AdminRandomMachineScreen
import com.example.ui.screens.AdminSavingsScreen
import com.example.ui.screens.AdminSubmittedCodesScreen
import com.example.ui.screens.AdminWithdrawalsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.OnboardingProfileScreen
import com.example.ui.screens.PlayerAnnouncementsScreen
import com.example.ui.screens.PlayerDepositScreen
import com.example.ui.screens.PlayerHistoryScreen
import com.example.ui.screens.PlayerHomeScreen
import com.example.ui.screens.PlayerIdentityScreen
import com.example.ui.screens.PlayerProfileScreen
import com.example.ui.screens.PlayerRandom6Screen
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBlack
import com.example.ui.theme.VaultSurface
import com.example.ui.theme.VaultSurfaceElevated
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.PlayerViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

private object PlayerRoutes {
    const val HOME = "player_home"
    const val IDENTITY = "player_identity"
    const val DEPOSIT = "player_deposit"
    const val RANDOM6 = "player_random6"
    const val HISTORY = "player_history"
    const val ANNOUNCEMENTS = "player_announcements"
    const val PROFILE = "player_profile"
}

private object AdminRoutes {
    const val DASHBOARD = "admin_dashboard"
    const val PLAYERS = "admin_players"
    const val DEPOSITS = "admin_deposits"
    const val CODES = "admin_codes"
    const val RANDOM = "admin_random"
    const val SAVINGS = "admin_savings"
    const val ARISAN = "admin_arisan"
    const val ANNOUNCEMENTS = "admin_announcements"
    const val WITHDRAWALS = "admin_withdrawals"
    const val AUDIT = "admin_audit"
}

@Composable
fun Random6Root() {
    val context = LocalContext.current
    if (FirebaseApp.getApps(context).isEmpty()) {
        FirebaseSetupRequiredScreen()
        return
    }
    val auth = Firebase.auth
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var attemptedAuto by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!attemptedAuto && auth.currentUser == null) {
            attemptedAuto = true
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedSessionHost(
                firebaseUser = user,
                onSignOut = {
                    signOutUser(credentialManager, scope)
                }
            )
        }
    }
}

@Composable
private fun FirebaseSetupRequiredScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VaultBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "RANDOM 6 belum terhubung",
                style = MaterialTheme.typography.titleLarge,
                color = CyberRed
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Aplikasi sudah terpasang, tetapi layanan Firebase belum dikonfigurasi. " +
                    "Hubungkan proyek Firebase dan tambahkan file google-services.json " +
                    "agar login Google dan penyimpanan data dapat digunakan.",
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun AuthenticatedSessionHost(
    firebaseUser: FirebaseUser,
    onSignOut: () -> Unit
) {
    val uid = firebaseUser.uid
    val playerViewModel: PlayerViewModel = viewModel(
        key = "player_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                PlayerViewModel(Random6Repository(db), uid)
            }
        }
    )

    val profileState by playerViewModel.userProfile.collectAsStateWithLifecycle()
    val isBusy by playerViewModel.isBusy.collectAsStateWithLifecycle()
    val actionMsg by playerViewModel.actionMessage.collectAsStateWithLifecycle()

    when (val state = profileState) {
        UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VaultBlack),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = ElectricCyan)
                    Spacer(Modifier.height(12.dp))
                    Text("Memuat akun RANDOM 6...", color = TextSecondary)
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VaultBlack)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                NeonCard(glowAccent = CyberRed) {
                    Text("Gagal Memuat Profil", style = MaterialTheme.typography.titleLarge, color = CyberRed)
                    Spacer(Modifier.height(6.dp))
                    Text(state.message, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = onSignOut) {
                        Text("Keluar & Coba Lagi", color = ElectricCyan)
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = state.data
            if (profile == null || !profile.profileCompleted) {
                OnboardingProfileScreen(
                    email = firebaseUser.email ?: "",
                    suggestedName = firebaseUser.displayName ?: "",
                    isBusy = isBusy,
                    errorMessage = actionMsg,
                    onSubmit = { fullName, phone, username, ewalletType, ewalletNumber ->
                        playerViewModel.completeOnboarding(
                            fullName = fullName,
                            phone = phone,
                            username = username,
                            ewalletType = ewalletType,
                            ewalletNumber = ewalletNumber
                        )
                    },
                    onSignOut = onSignOut
                )
            } else {
                val isAdmin = profile.role == "admin" ||
                    (firebaseUser.email.equals(AppConstants.PRIMARY_ADMIN_EMAIL, ignoreCase = true) && firebaseUser.isEmailVerified)

                var useAdminConsole by rememberSaveable(uid) { mutableStateOf(isAdmin) }

                if (isAdmin && useAdminConsole) {
                    val adminViewModel: AdminViewModel = viewModel(
                        key = "admin_$uid",
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY])
                                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                AdminViewModel(Random6Repository(db), uid)
                            }
                        }
                    )
                    AdminShell(
                        adminProfile = profile,
                        adminViewModel = adminViewModel,
                        onSwitchToPlayer = { useAdminConsole = false },
                        onLogout = onSignOut
                    )
                } else {
                    PlayerShell(
                        profile = profile,
                        playerViewModel = playerViewModel,
                        isAdmin = isAdmin,
                        onSwitchToAdmin = { useAdminConsole = true },
                        onLogout = onSignOut
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerShell(
    profile: UserProfile,
    playerViewModel: PlayerViewModel,
    isAdmin: Boolean,
    onSwitchToAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: PlayerRoutes.HOME

    val ewalletState by playerViewModel.ewalletAccount.collectAsStateWithLifecycle()
    val savingsState by playerViewModel.savingsBalance.collectAsStateWithLifecycle()
    val depositsState by playerViewModel.deposits.collectAsStateWithLifecycle()
    val codesState by playerViewModel.submittedCodes.collectAsStateWithLifecycle()
    val notificationsState by playerViewModel.notifications.collectAsStateWithLifecycle()
    val announcementsState by playerViewModel.announcements.collectAsStateWithLifecycle()
    val scheduleState by playerViewModel.arisanSchedule.collectAsStateWithLifecycle()
    val isBusy by playerViewModel.isBusy.collectAsStateWithLifecycle()
    val actionMessage by playerViewModel.actionMessage.collectAsStateWithLifecycle()

    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            playerViewModel.clearMessage()
        }
    }

    val tabs = listOf(
        NavTab(PlayerRoutes.HOME, "Beranda", Icons.Default.Home),
        NavTab(PlayerRoutes.DEPOSIT, "Setoran", Icons.Default.Savings),
        NavTab(PlayerRoutes.RANDOM6, "RANDOM 6", Icons.Default.Dialpad),
        NavTab(PlayerRoutes.ANNOUNCEMENTS, "Info", Icons.Default.Campaign),
        NavTab(PlayerRoutes.PROFILE, "Profil", Icons.Default.Person)
    )

    val title = when (currentRoute) {
        PlayerRoutes.HOME -> "RANDOM 6"
        PlayerRoutes.IDENTITY -> "Identitas Anggota"
        PlayerRoutes.DEPOSIT -> "Setoran Dana"
        PlayerRoutes.RANDOM6 -> "RANDOM 6"
        PlayerRoutes.HISTORY -> "Riwayat Aktivitas"
        PlayerRoutes.ANNOUNCEMENTS -> "Pengumuman Arisan"
        PlayerRoutes.PROFILE -> "Profil Akun"
        else -> "RANDOM 6"
    }

    val showBack = currentRoute == PlayerRoutes.IDENTITY || currentRoute == PlayerRoutes.HISTORY

    fun navigateSingleTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(VaultBlack)) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = VaultBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(title, color = TextPrimary) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = VaultSurface),
                    navigationIcon = {
                        if (showBack) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = ElectricCyan)
                            }
                        }
                    },
                    actions = {
                        if (isAdmin) {
                            IconButton(onClick = onSwitchToAdmin) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = "Buka Mode Admin", tint = NeonPurple)
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = VaultSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateSingleTop(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = ElectricCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(
                        containerColor = VaultSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        tabs.forEach { tab ->
                            NavigationRailItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateSingleTop(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val ewallet = (ewalletState as? UiState.Success)?.data
                    val savings = (savingsState as? UiState.Success)?.data
                    val deposits = (depositsState as? UiState.Success)?.data ?: emptyList()
                    val codes = (codesState as? UiState.Success)?.data ?: emptyList()
                    val notifs = (notificationsState as? UiState.Success)?.data ?: emptyList()
                    val anns = (announcementsState as? UiState.Success)?.data ?: emptyList()
                    val schedule = (scheduleState as? UiState.Success)?.data ?: emptyList()

                    NavHost(
                        navController = navController,
                        startDestination = PlayerRoutes.HOME,
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()
                    ) {
                        composable(PlayerRoutes.HOME) {
                            PlayerHomeScreen(
                                profile = profile,
                                ewallet = ewallet,
                                savings = savings,
                                deposits = deposits,
                                submittedCodes = codes,
                                announcements = anns,
                                notifications = notifs,
                                isAdmin = isAdmin,
                                onNavigateSetoran = { navigateSingleTop(PlayerRoutes.DEPOSIT) },
                                onNavigateRandom6 = { navigateSingleTop(PlayerRoutes.RANDOM6) },
                                onNavigatePengumuman = { navigateSingleTop(PlayerRoutes.ANNOUNCEMENTS) },
                                onNavigateIdentitas = { navController.navigate(PlayerRoutes.IDENTITY) },
                                onNavigateRiwayat = { navController.navigate(PlayerRoutes.HISTORY) },
                                onMarkNotificationRead = { playerViewModel.markNotificationRead(it) },
                                onSwitchToAdmin = onSwitchToAdmin
                            )
                        }
                        composable(PlayerRoutes.IDENTITY) {
                            PlayerIdentityScreen(profile = profile, ewallet = ewallet, savings = savings)
                        }
                        composable(PlayerRoutes.DEPOSIT) {
                            PlayerDepositScreen(
                                profile = profile,
                                deposits = deposits,
                                isBusy = isBusy,
                                onSubmitDeposit = { amt, target, ref, date, proof, done ->
                                    playerViewModel.submitDeposit(profile, amt, target, ref, date, proof, done)
                                }
                            )
                        }
                        composable(PlayerRoutes.RANDOM6) {
                            PlayerRandom6Screen(
                                profile = profile,
                                savings = savings,
                                deposits = deposits,
                                submittedCodes = codes,
                                isBusy = isBusy,
                                onSubmitSixDigitCode = { dep, digits, done ->
                                    playerViewModel.submitSixDigitCode(profile, dep, digits, done)
                                },
                                onNavigateSetoran = { navigateSingleTop(PlayerRoutes.DEPOSIT) }
                            )
                        }
                        composable(PlayerRoutes.HISTORY) {
                            PlayerHistoryScreen(
                                deposits = deposits,
                                submittedCodes = codes,
                                notifications = notifs,
                                onMarkNotificationRead = { playerViewModel.markNotificationRead(it) }
                            )
                        }
                        composable(PlayerRoutes.ANNOUNCEMENTS) {
                            PlayerAnnouncementsScreen(announcements = anns, schedule = schedule)
                        }
                        composable(PlayerRoutes.PROFILE) {
                            PlayerProfileScreen(
                                profile = profile,
                                ewallet = ewallet,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                onUpdateProfile = { name, phone, uname, wType, wNum ->
                                    playerViewModel.updateProfile(name, phone, uname, wType, wNum)
                                },
                                onSwitchToAdmin = onSwitchToAdmin,
                                onLogout = onLogout
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminShell(
    adminProfile: UserProfile,
    adminViewModel: AdminViewModel,
    onSwitchToPlayer: () -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AdminRoutes.DASHBOARD

    val usersState by adminViewModel.allUsers.collectAsStateWithLifecycle()
    val membersState by adminViewModel.allMembers.collectAsStateWithLifecycle()
    val walletsState by adminViewModel.allEwallets.collectAsStateWithLifecycle()
    val depositsState by adminViewModel.allDeposits.collectAsStateWithLifecycle()
    val codesState by adminViewModel.allSubmittedCodes.collectAsStateWithLifecycle()
    val balancesState by adminViewModel.allSavingsBalances.collectAsStateWithLifecycle()
    val scheduleState by adminViewModel.arisanSchedule.collectAsStateWithLifecycle()
    val announcementsState by adminViewModel.allAnnouncements.collectAsStateWithLifecycle()
    val withdrawalsState by adminViewModel.allWithdrawals.collectAsStateWithLifecycle()
    val randomHistoryState by adminViewModel.randomHistory.collectAsStateWithLifecycle()
    val auditLogsState by adminViewModel.auditLogs.collectAsStateWithLifecycle()
    val rollingDigits by adminViewModel.rollingDigits.collectAsStateWithLifecycle()
    val isRolling by adminViewModel.isRolling.collectAsStateWithLifecycle()
    val loadedProof by adminViewModel.loadedProof.collectAsStateWithLifecycle()
    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()
    val actionMessage by adminViewModel.actionMessage.collectAsStateWithLifecycle()

    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            adminViewModel.clearMessage()
        }
    }

    val tabs = listOf(
        NavTab(AdminRoutes.DASHBOARD, "Dashboard", Icons.Default.Dashboard),
        NavTab(AdminRoutes.DEPOSITS, "Dana", Icons.Default.FactCheck),
        NavTab(AdminRoutes.RANDOM, "Random", Icons.Default.Casino),
        NavTab(AdminRoutes.ARISAN, "Arisan", Icons.Default.EventNote)
    )

    val title = when (currentRoute) {
        AdminRoutes.DASHBOARD -> "Admin RANDOM 6"
        AdminRoutes.PLAYERS -> "Data Player"
        AdminRoutes.DEPOSITS -> "Konfirmasi Dana Masuk"
        AdminRoutes.CODES -> "Data Angka Player"
        AdminRoutes.RANDOM -> "MESIN RANDOM"
        AdminRoutes.SAVINGS -> "Tabungan Anggota"
        AdminRoutes.ARISAN -> "Manajemen Arisan"
        AdminRoutes.ANNOUNCEMENTS -> "Kelola Pengumuman"
        AdminRoutes.WITHDRAWALS -> "Riwayat Pencairan"
        AdminRoutes.AUDIT -> "Audit Log"
        else -> "Admin RANDOM 6"
    }

    val isSubModule = currentRoute !in tabs.map { it.route }

    fun navigateSingleTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(VaultBlack)) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = VaultBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(title, color = TextPrimary) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = VaultSurface),
                    navigationIcon = {
                        if (isSubModule) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = ElectricCyan)
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Keluar", tint = CyberRed)
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = VaultSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateSingleTop(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonPurple,
                                    selectedTextColor = NeonPurple,
                                    indicatorColor = NeonPurple.copy(alpha = 0.16f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("admin_nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(containerColor = VaultSurface, modifier = Modifier.fillMaxHeight()) {
                        tabs.forEach { tab ->
                            NavigationRailItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateSingleTop(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    val users = (usersState as? UiState.Success)?.data ?: emptyList()
                    val members = (membersState as? UiState.Success)?.data ?: emptyList()
                    val wallets = (walletsState as? UiState.Success)?.data ?: emptyList()
                    val deposits = (depositsState as? UiState.Success)?.data ?: emptyList()
                    val codes = (codesState as? UiState.Success)?.data ?: emptyList()
                    val balances = (balancesState as? UiState.Success)?.data ?: emptyList()
                    val schedule = (scheduleState as? UiState.Success)?.data ?: emptyList()
                    val anns = (announcementsState as? UiState.Success)?.data ?: emptyList()
                    val withdrawals = (withdrawalsState as? UiState.Success)?.data ?: emptyList()
                    val randHistory = (randomHistoryState as? UiState.Success)?.data ?: emptyList()
                    val logs = (auditLogsState as? UiState.Success)?.data ?: emptyList()

                    NavHost(
                        navController = navController,
                        startDestination = AdminRoutes.DASHBOARD,
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()
                    ) {
                        composable(AdminRoutes.DASHBOARD) {
                            AdminDashboardScreen(
                                adminProfile = adminProfile,
                                users = users,
                                deposits = deposits,
                                savingsBalances = balances,
                                withdrawals = withdrawals,
                                announcements = anns,
                                onNavigateModule = { route ->
                                    if (route in tabs.map { it.route }) navigateSingleTop(route)
                                    else navController.navigate(route)
                                },
                                onSwitchToPlayerPreview = onSwitchToPlayer
                            )
                        }
                        composable(AdminRoutes.PLAYERS) {
                            AdminPlayersScreen(
                                adminProfile = adminProfile,
                                users = users,
                                ewallets = wallets,
                                savingsBalances = balances,
                                deposits = deposits,
                                submittedCodes = codes,
                                onToggleStatus = { target -> adminViewModel.toggleMemberStatus(adminProfile, target) }
                            )
                        }
                        composable(AdminRoutes.DEPOSITS) {
                            AdminDepositsScreen(
                                deposits = deposits,
                                loadedProof = loadedProof,
                                isBusy = isBusy,
                                onLoadProof = { adminViewModel.loadDepositProof(it) },
                                onClearProof = { adminViewModel.clearLoadedProof() },
                                onVerifyDeposit = { dep, approve, note, done ->
                                    adminViewModel.verifyDeposit(adminProfile, dep, approve, note, done)
                                }
                            )
                        }
                        composable(AdminRoutes.CODES) {
                            AdminSubmittedCodesScreen(submittedCodes = codes)
                        }
                        composable(AdminRoutes.RANDOM) {
                            AdminRandomMachineScreen(
                                rollingDigits = rollingDigits,
                                isRolling = isRolling,
                                history = randHistory,
                                onStartRandom = { note -> adminViewModel.startRandomMachine(adminProfile, note) }
                            )
                        }
                        composable(AdminRoutes.SAVINGS) {
                            AdminSavingsScreen(balances = balances, members = members)
                        }
                        composable(AdminRoutes.ARISAN) {
                            AdminArisanScreen(
                                members = members,
                                ewallets = wallets,
                                schedule = schedule,
                                isBusy = isBusy,
                                onSaveSchedule = { id, m, period, turn, date, amt, done ->
                                    adminViewModel.saveArisanSchedule(adminProfile, id, m, period, turn, date, amt, done)
                                },
                                onDeleteSchedule = { adminViewModel.deleteArisanSchedule(adminProfile, it) },
                                onDisburse = { sch, walletSum, note, done ->
                                    adminViewModel.disburseArisan(adminProfile, sch, walletSum, note, done)
                                }
                            )
                        }
                        composable(AdminRoutes.ANNOUNCEMENTS) {
                            AdminAnnouncementsScreen(
                                members = members,
                                announcements = anns,
                                isBusy = isBusy,
                                onSaveAnnouncement = { existing, title, rec, amt, date, pStatus, notes, pub, reason, done ->
                                    adminViewModel.saveAnnouncement(adminProfile, existing, title, rec, amt, date, pStatus, notes, pub, reason, done)
                                }
                            )
                        }
                        composable(AdminRoutes.WITHDRAWALS) {
                            AdminWithdrawalsScreen(withdrawals = withdrawals)
                        }
                        composable(AdminRoutes.AUDIT) {
                            AdminAuditLogsScreen(logs = logs)
                        }
                    }
                }
            }
        }
    }
}
