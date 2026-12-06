package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.VlynciaDatabase
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.data.repository.MoneyRepository
import com.example.ui.VlynciaViewModel
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ManageWalletsSheet
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.TransactionEditorSheet
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.WalletEditorDialog
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverInk
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VlynciaTheme

enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("dashboard", R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    TRANSACTIONS("transactions", R.string.nav_transactions, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
    ANALYTICS("analytics", R.string.nav_analytics, Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    PLAN("plan", R.string.nav_plan, Icons.Rounded.Flag, Icons.Outlined.Flag)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        val database = VlynciaDatabase.getInstance(applicationContext)
        val repository = MoneyRepository(database)

        setContent {
            VlynciaTheme {
                val vm: VlynciaViewModel = viewModel(factory = VlynciaViewModel.factory(repository))
                VlynciaMoneyApp(viewModel = vm)
            }
        }
    }
}

@Composable
fun VlynciaMoneyApp(viewModel: VlynciaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDestination by remember { mutableStateOf(AppDestination.HOME) }
    var planSubTab by remember { mutableIntStateOf(0) }

    var showTransactionSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    var showManageWalletsSheet by remember { mutableStateOf(false) }
    var showWalletDialog by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<WalletEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ElevatedSlate,
                        contentColor = SilverInk,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        editingTransaction = null
                        showTransactionSheet = true
                    },
                    containerColor = CrimsonPrimary,
                    contentColor = SilverInk,
                    shape = RoundedCornerShape(18.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
                    modifier = Modifier.testTag("fab_add_transaction")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.action_add_transaction)
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = VelvetSurface,
                        contentColor = SilverInk,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrimsonGlow,
                                    selectedTextColor = CrimsonGlow,
                                    indicatorColor = CrimsonContainer,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = VelvetSurface,
                        contentColor = SilverInk,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(0.2f))
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CrimsonGlow,
                                    selectedTextColor = CrimsonGlow,
                                    indicatorColor = CrimsonContainer,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Crossfade(
                        targetState = currentDestination,
                        label = "main_tab_crossfade",
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) { dest ->
                        when (dest) {
                            AppDestination.HOME -> DashboardScreen(
                                state = state,
                                onPreviousMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onTogglePrivacy = viewModel::togglePrivacy,
                                onAddTransactionClick = {
                                    editingTransaction = null
                                    showTransactionSheet = true
                                },
                                onTransactionClick = { tx ->
                                    editingTransaction = tx
                                    showTransactionSheet = true
                                },
                                onSeeAllTransactionsClick = {
                                    currentDestination = AppDestination.TRANSACTIONS
                                },
                                onWalletClick = { wallet ->
                                    editingWallet = wallet
                                    showWalletDialog = true
                                },
                                onAddWalletClick = {
                                    editingWallet = null
                                    showWalletDialog = true
                                },
                                onManageWalletsClick = {
                                    showManageWalletsSheet = true
                                },
                                onOpenBudgetsClick = {
                                    planSubTab = 0
                                    currentDestination = AppDestination.PLAN
                                },
                                onOpenGoalsClick = {
                                    planSubTab = 1
                                    currentDestination = AppDestination.PLAN
                                }
                            )

                            AppDestination.TRANSACTIONS -> TransactionsScreen(
                                state = state,
                                onBackToHome = { currentDestination = AppDestination.HOME },
                                onPreviousMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onSearchChange = viewModel::updateSearchQuery,
                                onTypeFilterChange = viewModel::selectTypeFilter,
                                onWalletFilterChange = viewModel::selectWalletFilter,
                                onTransactionClick = { tx ->
                                    editingTransaction = tx
                                    showTransactionSheet = true
                                },
                                onAddTransactionClick = {
                                    editingTransaction = null
                                    showTransactionSheet = true
                                }
                            )

                            AppDestination.ANALYTICS -> AnalyticsScreen(
                                state = state,
                                onBackToHome = { currentDestination = AppDestination.HOME },
                                onPreviousMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onAddTransactionClick = {
                                    editingTransaction = null
                                    showTransactionSheet = true
                                }
                            )

                            AppDestination.PLAN -> PlanScreen(
                                state = state,
                                selectedSubTab = planSubTab,
                                onSelectSubTab = { planSubTab = it },
                                onBackToHome = { currentDestination = AppDestination.HOME },
                                onPreviousMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onSaveBudget = viewModel::saveBudget,
                                onDeleteBudget = viewModel::deleteBudget,
                                onSaveGoal = { id, name, target, current, iconKey, accentHex ->
                                    viewModel.saveSavingsGoal(
                                        existingId = id,
                                        name = name,
                                        targetAmount = target,
                                        currentAmount = current,
                                        targetDateMillis = null,
                                        iconKey = iconKey,
                                        accentHex = accentHex
                                    )
                                },
                                onDeleteGoal = viewModel::deleteSavingsGoal,
                                onDepositGoal = viewModel::depositToGoal
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTransactionSheet) {
        TransactionEditorSheet(
            wallets = state.wallets,
            initialTransaction = editingTransaction,
            onDismiss = { showTransactionSheet = false },
            onSave = { existingId, type, amount, categoryKey, walletId, destWalletId, note, ts ->
                viewModel.saveTransaction(
                    existingId = existingId,
                    type = type,
                    amount = amount,
                    categoryKey = categoryKey,
                    walletId = walletId,
                    destinationWalletId = destWalletId,
                    note = note,
                    timestamp = ts
                )
                showTransactionSheet = false
            },
            onDelete = { tx ->
                viewModel.deleteTransaction(tx)
                showTransactionSheet = false
            }
        )
    }

    if (showManageWalletsSheet) {
        ManageWalletsSheet(
            wallets = state.wallets,
            totalBalance = state.totalBalance,
            isHidden = state.isBalanceHidden,
            onDismiss = { showManageWalletsSheet = false },
            onAddWalletClick = {
                editingWallet = null
                showWalletDialog = true
            },
            onEditWalletClick = { wallet ->
                editingWallet = wallet
                showWalletDialog = true
            },
            onDeleteWalletClick = { wallet ->
                viewModel.deleteWallet(wallet)
            }
        )
    }

    if (showWalletDialog) {
        WalletEditorDialog(
            initialWallet = editingWallet,
            canDelete = state.wallets.size > 1,
            onDismiss = { showWalletDialog = false },
            onSave = { id, name, type, balance, accentHex, iconKey ->
                viewModel.saveWallet(id, name, type, balance, accentHex, iconKey)
                showWalletDialog = false
            },
            onDelete = { wallet ->
                viewModel.deleteWallet(wallet)
                showWalletDialog = false
            }
        )
    }
}
