package com.example

import android.Manifest
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.TransactionRecord
import com.example.notifications.NotificationAccessHelper
import com.example.security.AppThemeMode
import com.example.security.BiometricAuthHelper
import com.example.ui.MainViewModel
import com.example.ui.components.AppLockGateScreen
import com.example.ui.components.TransactionEditorDialog
import com.example.ui.navigation.AccountsRoute
import com.example.ui.navigation.CardVaultRoute
import com.example.ui.navigation.CommitmentsRoute
import com.example.ui.navigation.DashboardRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.CardVaultScreen
import com.example.ui.screens.CommitmentsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.KashTheme
import com.example.ui.theme.MonoMicroLabelStyle
import com.example.ui.theme.VaultTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as KashApplication
        setContent {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModel.factory(app)
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (state.themeMode) {
                AppThemeMode.CARBON -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> systemDark
            }

            DisposableEffect(useDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            KashTheme(darkTheme = useDarkTheme) {
                KashRoot(
                    activity = this,
                    viewModel = viewModel
                )
            }
        }
    }
}

private data class NavTabItem<T : Any>(
    val route: T,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun KashRoot(
    activity: FragmentActivity,
    viewModel: MainViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = VaultTheme.colors

    var lockError by remember { mutableStateOf<String?>(null) }
    var editingTransaction by remember { mutableStateOf<TransactionRecord?>(null) }
    var showTransactionDialog by remember { mutableStateOf(false) }
    var showInitialNotifPrompt by remember { mutableStateOf(false) }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val readGranted = grants[Manifest.permission.READ_SMS] == true
        viewModel.onSmsPermissionResult(readGranted)
        if (!state.isNotificationListenerEnabled) {
            showInitialNotifPrompt = true
        }
    }

    fun requestLocalSmsAccess() {
        smsPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.READ_SMS,
                Manifest.permission.RECEIVE_SMS
            )
        )
    }

    // Automatically ask for Local SMS permission once on initial app load
    LaunchedEffect(state.isAppUnlocked, state.hasPromptedInitialSetup, state.hasSmsPermission) {
        if (state.isAppUnlocked && !state.hasPromptedInitialSetup) {
            if (!state.hasSmsPermission) {
                requestLocalSmsAccess()
            } else {
                viewModel.markInitialSetupPrompted()
                if (!state.isNotificationListenerEnabled) {
                    showInitialNotifPrompt = true
                }
            }
        }
    }

    // Silently refresh permissions & auto-sync local SMS whenever user returns to app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun triggerAppUnlock() {
        BiometricAuthHelper.authenticate(
            activity = activity,
            title = activity.getString(R.string.biometric_app_lock_title),
            subtitle = activity.getString(R.string.biometric_app_lock_subtitle),
            onSuccess = {
                lockError = null
                viewModel.markAppUnlocked()
            },
            onError = { err ->
                lockError = err
            }
        )
    }

    LaunchedEffect(state.appLockEnabled, state.isAppUnlocked) {
        if (state.appLockEnabled && !state.isAppUnlocked) {
            triggerAppUnlock()
        }
    }

    if (state.appLockEnabled && !state.isAppUnlocked) {
        AppLockGateScreen(
            errorMessage = lockError,
            onUnlockClick = { triggerAppUnlock() }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val tabs = remember {
        listOf(
            NavTabItem(
                route = DashboardRoute,
                label = "Home",
                selectedIcon = Icons.Filled.Dashboard,
                unselectedIcon = Icons.Outlined.Dashboard,
                testTag = "tab_dashboard"
            ),
            NavTabItem(
                route = AccountsRoute,
                label = "Banks",
                selectedIcon = Icons.Filled.AccountBalance,
                unselectedIcon = Icons.Outlined.AccountBalance,
                testTag = "tab_accounts"
            ),
            NavTabItem(
                route = CardVaultRoute,
                label = "Vault",
                selectedIcon = Icons.Filled.CreditCard,
                unselectedIcon = Icons.Outlined.CreditCard,
                testTag = "tab_card_vault"
            ),
            NavTabItem(
                route = CommitmentsRoute,
                label = "EMIs",
                selectedIcon = Icons.Filled.EventRepeat,
                unselectedIcon = Icons.Outlined.EventRepeat,
                testTag = "tab_commitments"
            ),
            NavTabItem(
                route = SettingsRoute,
                label = "More",
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "tab_settings"
            )
        )
    }

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.canvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    VaultBottomNavBar(
                        tabs = tabs,
                        isSelected = { tab -> currentDestination?.hasRoute(tab.route::class) == true },
                        onSelect = { tab -> navigateToTab(tab.route) }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = colors.card
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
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
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = DashboardRoute,
                    modifier = Modifier.weight(1f)
                ) {
                    composable<DashboardRoute> {
                        DashboardScreen(
                            state = state,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onTypeFilterChange = viewModel::updateTypeFilter,
                            onSourceFilterChange = viewModel::updateSourceFilter,
                            onCategoryFilterChange = viewModel::updateCategoryFilter,
                            onConfirmSalary = viewModel::confirmSalarySuggestion,
                            onConfirmRecurring = viewModel::confirmRecurringSuggestion,
                            onDismissSuggestion = viewModel::dismissSuggestion,
                            onSyncLocalSms = viewModel::syncFromLocalSms,
                            onDismissSmsSyncMessage = viewModel::dismissSmsSyncMessage,
                            onAddTransactionClick = {
                                editingTransaction = null
                                showTransactionDialog = true
                            },
                            onTransactionClick = { tx ->
                                editingTransaction = tx
                                showTransactionDialog = true
                            },
                            onQuickCategorize = viewModel::quickCategorizeTransaction,
                            onNavigateToAccounts = { navigateToTab(AccountsRoute) },
                            onNavigateToCommitments = { navigateToTab(CommitmentsRoute) }
                        )
                    }

                    composable<AccountsRoute> {
                        AccountsScreen(
                            accounts = state.bankAccounts,
                            totalNetBalance = state.totalNetBankBalance,
                            hasSmsPermission = state.hasSmsPermission,
                            isSyncingSms = state.isSyncingSms,
                            onSyncSms = viewModel::syncFromLocalSms,
                            onRequestSmsPermission = { requestLocalSmsAccess() },
                            onSaveAccount = viewModel::saveBankAccount,
                            onAdjustBalance = viewModel::adjustBankBalance,
                            onDeleteAccount = viewModel::deleteBankAccount
                        )
                    }

                    composable<CardVaultRoute> {
                        CardVaultScreen(
                            cards = state.creditCards,
                            unlockedSecrets = state.unlockedSecrets,
                            clipboardCountdown = state.clipboardCountdown,
                            onSaveCard = viewModel::saveCreditCard,
                            onDeleteCard = viewModel::deleteCreditCard,
                            onRequestUnlockCard = viewModel::unlockCardSecret,
                            onLockAllCards = viewModel::lockAllCardSecrets,
                            onCopyField = viewModel::copyCardField,
                            onClearClipboardNow = viewModel::clearClipboardNow,
                            getExistingSecretForEdit = { id ->
                                state.unlockedSecrets[id]
                            }
                        )
                    }

                    composable<CommitmentsRoute> {
                        CommitmentsScreen(
                            commitments = state.commitments,
                            bankAccounts = state.bankAccounts,
                            creditCards = state.creditCards,
                            onSaveCommitment = viewModel::saveCommitment,
                            onDeleteCommitment = viewModel::deleteCommitment
                        )
                    }

                    composable<SettingsRoute> {
                        SettingsScreen(
                            state = state,
                            onSelectThemeMode = viewModel::setThemeMode,
                            onToggleAppLock = viewModel::setAppLockEnabled,
                            onToggleLowBalanceAlerts = viewModel::setLowBalanceAlertsEnabled,
                            onRunLowBalanceCheckNow = viewModel::triggerImmediateLowBalanceCheck,
                            onOpenNotificationListenerSettings = {
                                NotificationAccessHelper.openNotificationListenerSettings(context)
                            }
                        )
                    }
                }
            }
        }
    }

    // One-time prompt on initial app load for optional UPI/Email notification capture (<= ₹500)
    if (showInitialNotifPrompt && !state.isNotificationListenerEnabled) {
        AlertDialog(
            onDismissRequest = { showInitialNotifPrompt = false },
            containerColor = colors.card,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "Track UPI Payments Under ₹500?",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
            },
            text = {
                Text(
                    text = "Banks often skip SMS for small UPI payments. Allow local Notification Access so Kash can also capture GPay, PhonePe, Paytm & bank email alerts offline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showInitialNotifPrompt = false
                        NotificationAccessHelper.openNotificationListenerSettings(context)
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.pillActiveBg,
                        contentColor = colors.pillActiveText
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Enable")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showInitialNotifPrompt = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Not Now", color = colors.inkMuted)
                }
            }
        )
    }

    if (showTransactionDialog) {
        TransactionEditorDialog(
            existing = editingTransaction,
            bankAccounts = state.bankAccounts,
            creditCards = state.creditCards,
            onDismiss = { showTransactionDialog = false },
            onSave = { existing, type, amount, sourceType, sourceId, merchant, timestamp, category ->
                viewModel.saveManualTransaction(
                    existingTransaction = existing,
                    type = type,
                    amount = amount,
                    linkedSourceType = sourceType,
                    linkedSourceId = sourceId,
                    merchantOrPayee = merchant,
                    timestamp = timestamp,
                    category = category
                )
                showTransactionDialog = false
            },
            onDelete = { id ->
                viewModel.deleteTransaction(id)
                showTransactionDialog = false
            },
            onSetAsSalaryCycleDate = { ts ->
                viewModel.setSalaryCycleFromTransaction(ts)
                showTransactionDialog = false
            }
        )
    }
}

@Composable
private fun VaultBottomNavBar(
    tabs: List<NavTabItem<out Any>>,
    isSelected: (NavTabItem<out Any>) -> Boolean,
    onSelect: (NavTabItem<out Any>) -> Unit
) {
    val colors = VaultTheme.colors
    val dockShape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, colors.canvas.copy(alpha = 0.96f))
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (!colors.isDark) {
                        Modifier.shadow(
                            elevation = 14.dp,
                            shape = dockShape,
                            ambientColor = colors.shadow.copy(alpha = 0.08f),
                            spotColor = colors.shadow.copy(alpha = 0.09f)
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(dockShape)
                .background(colors.card.copy(alpha = 0.98f))
                .border(BorderStroke(1.dp, colors.border.copy(alpha = if (colors.isDark) 0.7f else 0.9f)), dockShape)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = isSelected(tab)
                val interactionSource = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag(tab.testTag)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (selected) {
                                colors.brandSoft
                            } else {
                                Color.Transparent
                            }
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onSelect(tab) }
                        )
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = if (selected) colors.brand else colors.inkMuted,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Medium
                        ),
                        color = if (selected) colors.brand else colors.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
