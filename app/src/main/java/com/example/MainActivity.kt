package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.VlynciaDatabase
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.data.repository.MoneyRepository
import com.example.ui.VlynciaViewModel
import com.example.ui.components.brutalShadow
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BankCardDetailSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InfoScreen
import com.example.ui.screens.ManageWalletsSheet
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.TransactionEditorSheet
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.WalletEditorSheet
import com.example.ui.theme.BrutalCanvas
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MutedSilver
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
    PLAN("plan", R.string.nav_plan, Icons.Rounded.Flag, Icons.Outlined.Flag),
    INFO("info", R.string.nav_info, Icons.Rounded.Info, Icons.Outlined.Info)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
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
    var defaultNewTxType by remember { mutableStateOf(TransactionType.EXPENSE) }

    var showManageWalletsSheet by remember { mutableStateOf(false) }
    var manageWalletsInitialTab by remember { mutableIntStateOf(0) }
    var showWalletEditorSheet by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<WalletEntity?>(null) }
    var defaultNewWalletType by remember { mutableStateOf(WalletType.BANK) }
    var selectedCardDetailWalletId by remember { mutableStateOf<Long?>(null) }

    val openNewTransaction: (TransactionType) -> Unit = { type ->
        editingTransaction = null
        defaultNewTxType = type
        showTransactionSheet = true
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BrutalCanvas)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BrutalCanvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrutalInk,
                        border = BorderStroke(2.dp, BrutalInk),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Snackbar(
                            snackbarData = data,
                            containerColor = BrutalInk,
                            contentColor = BrutalYellow,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            },
            floatingActionButton = {
                if (currentDestination != AppDestination.INFO) {
                    val fabShape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .brutalShadow(cornerRadius = 16.dp, shadowOffset = 4.dp)
                            .size(56.dp)
                            .clip(fabShape)
                            .background(CrimsonPrimary)
                            .border(2.dp, BrutalInk, fabShape)
                            .clickable { openNewTransaction(TransactionType.EXPENSE) }
                            .testTag("fab_add_transaction"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.action_add_transaction),
                            tint = BrutalWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    Column {
                        HorizontalDivider(color = BrutalInk, thickness = 2.dp)
                        NavigationBar(
                            containerColor = BrutalWhite,
                            contentColor = BrutalInk,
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
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.5.sp,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrutalInk,
                                        selectedTextColor = BrutalInk,
                                        indicatorColor = BrutalYellow,
                                        unselectedIconColor = MutedSilver,
                                        unselectedTextColor = MutedSilver
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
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
                        containerColor = BrutalWhite,
                        contentColor = BrutalInk,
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
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                        )
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrutalInk,
                                    selectedTextColor = BrutalInk,
                                    indicatorColor = BrutalYellow,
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
                                onQuickAddClick = openNewTransaction,
                                onTransactionClick = { tx ->
                                    editingTransaction = tx
                                    showTransactionSheet = true
                                },
                                onSeeAllTransactionsClick = {
                                    currentDestination = AppDestination.TRANSACTIONS
                                },
                                onWalletClick = { wallet ->
                                    if (wallet.walletType == WalletType.BANK) {
                                        viewModel.checkDueBankAdminFees()
                                        selectedCardDetailWalletId = wallet.id
                                    } else {
                                        editingWallet = wallet
                                        showWalletEditorSheet = true
                                    }
                                },
                                onAddWalletClick = {
                                    editingWallet = null
                                    defaultNewWalletType = WalletType.BANK
                                    showWalletEditorSheet = true
                                },
                                onManageWalletsClick = {
                                    viewModel.checkDueBankAdminFees()
                                    manageWalletsInitialTab = 0
                                    showManageWalletsSheet = true
                                },
                                onOpenCardsClick = {
                                    viewModel.checkDueBankAdminFees()
                                    manageWalletsInitialTab = 1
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
                                onAddTransactionClick = { openNewTransaction(TransactionType.EXPENSE) }
                            )

                            AppDestination.ANALYTICS -> AnalyticsScreen(
                                state = state,
                                onBackToHome = { currentDestination = AppDestination.HOME },
                                onPreviousMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onPreviousAnalyticsYear = { viewModel.shiftAnalyticsYear(-1) },
                                onNextAnalyticsYear = { viewModel.shiftAnalyticsYear(1) },
                                onSelectAnalyticsYear = viewModel::selectAnalyticsYear,
                                onToggleComparisonYear = viewModel::toggleComparisonYear,
                                onSetComparisonYears = viewModel::setComparisonYears,
                                onAddTransactionClick = { openNewTransaction(TransactionType.EXPENSE) },
                                onExportMessage = viewModel::showSnackbar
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
                                onSaveGoal = { id, name, target, current, iconKey, accentHex, photoUri ->
                                    viewModel.saveSavingsGoal(
                                        existingId = id,
                                        name = name,
                                        targetAmount = target,
                                        currentAmount = current,
                                        targetDateMillis = null,
                                        iconKey = iconKey,
                                        accentHex = accentHex,
                                        photoUri = photoUri
                                    )
                                },
                                onUpdateGoalPhoto = viewModel::updateGoalPhoto,
                                onDeleteGoal = viewModel::deleteSavingsGoal,
                                onDepositGoal = viewModel::depositToGoal
                            )

                            AppDestination.INFO -> InfoScreen(
                                onBackToHome = { currentDestination = AppDestination.HOME }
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
            defaultType = defaultNewTxType,
            onDismiss = { showTransactionSheet = false },
            onSave = { existingId, type, amount, categoryKey, customCategoryName, walletId, destWalletId, recipientProvider, recipientAccountNumber, recipientName, adminFee, note, ts ->
                viewModel.saveTransaction(
                    existingId = existingId,
                    type = type,
                    amount = amount,
                    categoryKey = categoryKey,
                    customCategoryName = customCategoryName,
                    walletId = walletId,
                    destinationWalletId = destWalletId,
                    recipientProvider = recipientProvider,
                    recipientAccountNumber = recipientAccountNumber,
                    recipientName = recipientName,
                    adminFee = adminFee,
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
            bankWallets = state.bankWallets,
            totalBalance = state.totalBalance,
            totalBankBalance = state.totalBankBalance,
            totalMonthlyAdminFees = state.totalMonthlyAdminFees,
            isHidden = state.isBalanceHidden,
            initialTab = manageWalletsInitialTab,
            onDismiss = { showManageWalletsSheet = false },
            onAddWalletClick = { type ->
                editingWallet = null
                defaultNewWalletType = type
                showWalletEditorSheet = true
            },
            onEditWalletClick = { wallet ->
                editingWallet = wallet
                showWalletEditorSheet = true
            },
            onDeleteWalletClick = { wallet ->
                if (selectedCardDetailWalletId == wallet.id) {
                    selectedCardDetailWalletId = null
                }
                viewModel.deleteWallet(wallet)
            },
            onCardClick = { cardWallet ->
                selectedCardDetailWalletId = cardWallet.id
            }
        )
    }

    val liveCardDetailWallet = selectedCardDetailWalletId?.let { id ->
        state.wallets.firstOrNull { it.id == id }
    }
    if (liveCardDetailWallet != null) {
        BankCardDetailSheet(
            cardWallet = liveCardDetailWallet,
            allTransactions = state.allTransactions,
            isBalanceHidden = state.isBalanceHidden,
            onDismiss = { selectedCardDetailWalletId = null },
            onEditCardClick = { card ->
                editingWallet = card
                showWalletEditorSheet = true
            },
            onDeductAdminNowClick = { walletId ->
                viewModel.deductAdminFeeManually(walletId)
            }
        )
    }

    if (showWalletEditorSheet) {
        WalletEditorSheet(
            initialWallet = editingWallet,
            defaultType = defaultNewWalletType,
            canDelete = state.wallets.size > 1,
            onDismiss = { showWalletEditorSheet = false },
            onSave = { id, name, type, balance, accentHex, iconKey, accountNumber, cardPresetId, cardName, cardNetwork, cardHolderName, monthlyAdminFee, autoDeductAdminFee, adminFeeDeductionDay, lastAdminFeeDeductedPeriod, cardThemeKey ->
                viewModel.saveWallet(
                    existingId = id,
                    name = name,
                    type = type,
                    balance = balance,
                    accentHex = accentHex,
                    iconKey = iconKey,
                    accountNumber = accountNumber,
                    cardPresetId = cardPresetId,
                    cardName = cardName,
                    cardNetwork = cardNetwork,
                    cardHolderName = cardHolderName,
                    monthlyAdminFee = monthlyAdminFee,
                    autoDeductAdminFee = autoDeductAdminFee,
                    adminFeeDeductionDay = adminFeeDeductionDay,
                    lastAdminFeeDeductedPeriod = lastAdminFeeDeductedPeriod,
                    cardThemeKey = cardThemeKey
                )
                showWalletEditorSheet = false
            },
            onDelete = { wallet ->
                if (selectedCardDetailWalletId == wallet.id) {
                    selectedCardDetailWalletId = null
                }
                viewModel.deleteWallet(wallet)
                showWalletEditorSheet = false
            }
        )
    }
}
