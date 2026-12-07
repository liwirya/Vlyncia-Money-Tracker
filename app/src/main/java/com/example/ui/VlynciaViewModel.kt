package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryCatalog
import com.example.data.model.CategoryMeta
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.data.repository.AdminFeeDeductionResult
import com.example.data.repository.MoneyRepository
import com.example.data.repository.WalletBalanceCalculator
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BudgetStatus {
    SAFE, WARNING, OVER
}

data class BudgetProgressItem(
    val budget: BudgetEntity,
    val category: CategoryMeta,
    val spentAmount: Long
) {
    val remainingAmount: Long get() = budget.limitAmount - spentAmount
    val rawRatio: Float get() = if (budget.limitAmount > 0L) spentAmount.toFloat() / budget.limitAmount.toFloat() else 0f
    val clampedProgress: Float get() = rawRatio.coerceIn(0f, 1f)
    val percentage: Int get() = (rawRatio * 100f).toInt()
    val status: BudgetStatus
        get() = when {
            rawRatio > 1f -> BudgetStatus.OVER
            rawRatio >= 0.8f -> BudgetStatus.WARNING
            else -> BudgetStatus.SAFE
        }
}

data class CategoryBreakdownItem(
    val category: CategoryMeta,
    val amount: Long,
    val percentage: Float,
    val transactionCount: Int
)

data class MonthlyTrendPoint(
    val monthKey: String,
    val label: String,
    val fullLabel: String,
    val income: Long,
    val expense: Long
) {
    val net: Long get() = income - expense
}

data class YearlyComparisonPoint(
    val year: Int,
    val totalIncome: Long,
    val totalExpense: Long,
    val netSavings: Long,
    val savingsRatePercent: Int?,
    val expenseChangePercent: Double?,
    val incomeChangePercent: Double?
)

data class DayTransactionGroup(
    val dayKey: String,
    val headerLabel: String,
    val netAmount: Long,
    val items: List<TransactionEntity>
)

data class VlynciaUiState(
    val selectedMonthKey: String = DateTimeHelper.currentMonthKey(),
    val selectedAnalyticsYear: Int = DateTimeHelper.currentYear(),
    val isBalanceHidden: Boolean = false,
    val wallets: List<WalletEntity> = emptyList(),
    val bankWallets: List<WalletEntity> = emptyList(),
    /** Total Aset / Total Saldo Semua Dompet (Tunai + Bank + E-Wallet). */
    val totalBalance: Long = 0L,
    val totalBankBalance: Long = 0L,
    val totalMonthlyAdminFees: Long = 0L,
    val monthlyIncome: Long = 0L,
    val monthlyExpense: Long = 0L,
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedTypeFilter: TransactionType? = null,
    val selectedWalletFilterId: Long? = null,
    val groupedFilteredTransactions: List<DayTransactionGroup> = emptyList(),
    val expenseBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val incomeBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val sixMonthTrend: List<MonthlyTrendPoint> = emptyList(),
    val yearlyMonthlyTrend: List<MonthlyTrendPoint> = emptyList(),
    val avgMonthlyExpense: Long = 0L,
    val activeExpenseMonthsCount: Int = 0,
    val highestExpenseMonth: MonthlyTrendPoint? = null,
    val selectedComparisonYears: List<Int> = listOf(
        DateTimeHelper.currentYear() - 2,
        DateTimeHelper.currentYear() - 1,
        DateTimeHelper.currentYear()
    ),
    val yearlyComparison: List<YearlyComparisonPoint> = emptyList(),
    val avgDailyExpense: Long = 0L,
    val savingsRatePercent: Int? = null,
    val budgetItems: List<BudgetProgressItem> = emptyList(),
    val totalBudgetLimit: Long = 0L,
    val totalBudgetSpent: Long = 0L,
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val totalGoalsSaved: Long = 0L,
    val totalGoalsTarget: Long = 0L
) {
    /**
     * Rumus wajib Total Saldo Bersih (Arus Kas Bersih):
     * Total Saldo Bersih = Total Pemasukan - Total Pengeluaran
     */
    val netCashflow: Long get() = monthlyIncome - monthlyExpense
    val totalAssets: Long get() = totalBalance
    val walletsById: Map<Long, WalletEntity> get() = wallets.associateBy { it.id }
}

private data class FilterState(
    val monthKey: String,
    val analyticsYear: Int,
    val comparisonYears: Set<Int>,
    val isBalanceHidden: Boolean,
    val searchQuery: String,
    val typeFilter: TransactionType?,
    val walletFilterId: Long?
)

private data class ExpenseSlice(
    val categoryKey: String,
    val customCategoryName: String,
    val amount: Long
)

@OptIn(ExperimentalCoroutinesApi::class)
class VlynciaViewModel(
    private val repository: MoneyRepository
) : ViewModel() {

    private val _selectedMonthKey = MutableStateFlow(DateTimeHelper.currentMonthKey())
    private val _selectedAnalyticsYear = MutableStateFlow(DateTimeHelper.currentYear())
    private val _selectedComparisonYears = MutableStateFlow(
        setOf(
            DateTimeHelper.currentYear() - 2,
            DateTimeHelper.currentYear() - 1,
            DateTimeHelper.currentYear()
        )
    )
    private val _isBalanceHidden = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedTypeFilter = MutableStateFlow<TransactionType?>(null)
    private val _selectedWalletFilterId = MutableStateFlow<Long?>(null)

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureStarterWallets()
            repository.reconcileAllWalletBalances()
            val deductedCount = repository.processDueBankAdminFees()
            if (deductedCount > 0) {
                _snackbarMessages.tryEmit(
                    "$deductedCount potongan biaya admin bulanan kartu bank otomatis dicatat"
                )
            }
        }
    }

    private val baseFilterFlow = combine(
        _selectedMonthKey,
        _selectedAnalyticsYear,
        _selectedComparisonYears,
        _isBalanceHidden
    ) { monthKey, analyticsYear, comparisonYears, hidden ->
        BaseFilterSnapshot(monthKey, analyticsYear, comparisonYears, hidden)
    }

    private val filterState = combine(
        baseFilterFlow,
        _searchQuery,
        _selectedTypeFilter,
        _selectedWalletFilterId
    ) { base, query, typeFilter, walletId ->
        FilterState(
            monthKey = base.monthKey,
            analyticsYear = base.analyticsYear,
            comparisonYears = base.comparisonYears,
            isBalanceHidden = base.isBalanceHidden,
            searchQuery = query,
            typeFilter = typeFilter,
            walletFilterId = walletId
        )
    }

    private val monthlyTransactionsFlow = _selectedMonthKey.flatMapLatest { monthKey ->
        repository.observeTransactionsForMonth(monthKey)
    }

    private val monthlyBudgetsFlow = _selectedMonthKey.flatMapLatest { monthKey ->
        repository.observeBudgetsForMonth(monthKey)
    }

    private val coreDataFlow = combine(
        repository.wallets,
        monthlyTransactionsFlow,
        monthlyBudgetsFlow,
        repository.savingsGoals,
        repository.allTransactions
    ) { wallets, monthTxs, monthBudgets, goals, allTxs ->
        CoreDataSnapshot(wallets, monthTxs, monthBudgets, goals, allTxs)
    }

    val uiState: StateFlow<VlynciaUiState> = combine(
        filterState,
        coreDataFlow
    ) { filters, data ->
        // Single source of truth: compute every wallet's exact live balance from initialBalance + allTransactions
        val effectiveWallets = WalletBalanceCalculator.recomputeWallets(data.wallets, data.allTxs)
        val totalBalance = effectiveWallets.sumOf { it.balance }
        val bankWallets = effectiveWallets.filter { it.walletType == WalletType.BANK }
        val totalBankBalance = bankWallets.sumOf { it.balance }
        val totalMonthlyAdminFees = bankWallets
            .filter { it.autoDeductAdminFee && it.monthlyAdminFee > 0L }
            .sumOf { it.monthlyAdminFee }

        val monthlyIncome = data.monthTxs.sumOf { WalletBalanceCalculator.effectiveIncomeAmount(it) }
        val monthlyExpense = data.monthTxs.sumOf { WalletBalanceCalculator.effectiveExpenseAmount(it) }

        val queryLower = filters.searchQuery.trim().lowercase()
        val filteredTxs = data.monthTxs.filter { tx ->
            val matchesType = filters.typeFilter == null || tx.transactionType == filters.typeFilter
            val matchesWallet = filters.walletFilterId == null ||
                tx.walletId == filters.walletFilterId ||
                tx.destinationWalletId == filters.walletFilterId
            val matchesQuery = queryLower.isEmpty() ||
                tx.note.lowercase().contains(queryLower) ||
                tx.displayCategoryLabel().lowercase().contains(queryLower) ||
                CategoryCatalog.find(tx.categoryKey).label.lowercase().contains(queryLower)
            matchesType && matchesWallet && matchesQuery
        }

        val grouped = filteredTxs
            .groupBy { DateTimeHelper.dayGroupKey(it.timestamp) }
            .entries
            .sortedByDescending { it.key }
            .map { (dayKey, items) ->
                val dayNet = items.sumOf { tx ->
                    WalletBalanceCalculator.effectiveIncomeAmount(tx) -
                        WalletBalanceCalculator.effectiveExpenseAmount(tx)
                }
                DayTransactionGroup(
                    dayKey = dayKey,
                    headerLabel = DateTimeHelper.formatDayHeader(items.first().timestamp),
                    netAmount = dayNet,
                    items = items
                )
            }

        val expenseSlices = buildList {
            for (tx in data.monthTxs) {
                when (tx.transactionType) {
                    TransactionType.EXPENSE -> add(
                        ExpenseSlice(tx.categoryKey, tx.customCategoryName, tx.amount)
                    )
                    TransactionType.TRANSFER -> if (tx.adminFee > 0L) {
                        add(ExpenseSlice("bank_admin", "", tx.adminFee))
                    }
                    TransactionType.INCOME -> Unit
                }
            }
        }

        val expenseByCategoryKey = expenseSlices.groupBy { it.categoryKey }

        val expenseBreakdown = expenseSlices
            .groupBy { slice ->
                if (CategoryCatalog.isOtherCategory(slice.categoryKey) && slice.customCategoryName.isNotBlank()) {
                    "${slice.categoryKey}::${slice.customCategoryName.trim().lowercase()}"
                } else {
                    slice.categoryKey
                }
            }
            .entries
            .map { (_, list) ->
                val sample = list.first()
                val baseMeta = CategoryCatalog.find(sample.categoryKey)
                val resolvedMeta = if (CategoryCatalog.isOtherCategory(sample.categoryKey) && sample.customCategoryName.isNotBlank()) {
                    baseMeta.copy(label = sample.customCategoryName.trim())
                } else {
                    baseMeta
                }
                val sum = list.sumOf { it.amount }
                CategoryBreakdownItem(
                    category = resolvedMeta,
                    amount = sum,
                    percentage = if (monthlyExpense > 0L) (sum.toFloat() / monthlyExpense.toFloat()) else 0f,
                    transactionCount = list.size
                )
            }
            .sortedByDescending { it.amount }

        val incomeBreakdown = data.monthTxs
            .filter { it.transactionType == TransactionType.INCOME }
            .groupBy { tx ->
                if (CategoryCatalog.isOtherCategory(tx.categoryKey) && tx.customCategoryName.isNotBlank()) {
                    "${tx.categoryKey}::${tx.customCategoryName.trim().lowercase()}"
                } else {
                    tx.categoryKey
                }
            }
            .entries
            .map { (_, list) ->
                val sample = list.first()
                val baseMeta = CategoryCatalog.find(sample.categoryKey)
                val resolvedMeta = if (CategoryCatalog.isOtherCategory(sample.categoryKey) && sample.customCategoryName.isNotBlank()) {
                    baseMeta.copy(label = sample.customCategoryName.trim())
                } else {
                    baseMeta
                }
                val sum = list.sumOf { it.amount }
                CategoryBreakdownItem(
                    category = resolvedMeta,
                    amount = sum,
                    percentage = if (monthlyIncome > 0L) (sum.toFloat() / monthlyIncome.toFloat()) else 0f,
                    transactionCount = list.size
                )
            }
            .sortedByDescending { it.amount }

        val allTxsByMonth = data.allTxs.groupBy { it.monthKey }

        // 1. 6-Month Cashflow Trend
        val sixMonthKeys = DateTimeHelper.recentMonthKeysEndingAt(filters.monthKey, 6)
        val sixMonthTrend = sixMonthKeys.map { mKey ->
            val list = allTxsByMonth[mKey].orEmpty()
            MonthlyTrendPoint(
                monthKey = mKey,
                label = DateTimeHelper.formatMonthLabelOnly(mKey),
                fullLabel = DateTimeHelper.formatMonthFull(mKey),
                income = list.sumOf { WalletBalanceCalculator.effectiveIncomeAmount(it) },
                expense = list.sumOf { WalletBalanceCalculator.effectiveExpenseAmount(it) }
            )
        }

        // 2. Full-Year Monthly Trend (January - December for selectedAnalyticsYear)
        val yearMonthKeys = DateTimeHelper.monthKeysForYear(filters.analyticsYear)
        val yearlyMonthlyTrend = yearMonthKeys.map { mKey ->
            val list = allTxsByMonth[mKey].orEmpty()
            MonthlyTrendPoint(
                monthKey = mKey,
                label = DateTimeHelper.formatMonthLabelOnly(mKey),
                fullLabel = DateTimeHelper.formatMonthFull(mKey),
                income = list.sumOf { WalletBalanceCalculator.effectiveIncomeAmount(it) },
                expense = list.sumOf { WalletBalanceCalculator.effectiveExpenseAmount(it) }
            )
        }
        val activeExpenseMonths = yearlyMonthlyTrend.filter { it.expense > 0L }
        val avgMonthlyExpense = if (activeExpenseMonths.isNotEmpty()) {
            activeExpenseMonths.sumOf { it.expense } / activeExpenseMonths.size
        } else 0L
        val highestExpenseMonth = activeExpenseMonths.maxByOrNull { it.expense }

        // 3. Year-over-Year (YoY) Multi-Year Comparison (freely chosen by user)
        val txsByYear = data.allTxs.groupBy { DateTimeHelper.yearFromMonthKey(it.monthKey) }
        val sortedSelectedYears = filters.comparisonYears
            .ifEmpty { setOf(DateTimeHelper.currentYear()) }
            .sorted()

        val yearlyComparison = sortedSelectedYears.map { yr ->
            val yearTxs = txsByYear[yr].orEmpty()
            val inc = yearTxs.sumOf { WalletBalanceCalculator.effectiveIncomeAmount(it) }
            val exp = yearTxs.sumOf { WalletBalanceCalculator.effectiveExpenseAmount(it) }
            val net = inc - exp
            val sRate = if (inc > 0L) ((net.toDouble() / inc.toDouble()) * 100.0).toInt() else null

            val prevTxs = txsByYear[yr - 1].orEmpty()
            val prevInc = prevTxs.sumOf { WalletBalanceCalculator.effectiveIncomeAmount(it) }
            val prevExp = prevTxs.sumOf { WalletBalanceCalculator.effectiveExpenseAmount(it) }

            val expChange = if (prevExp > 0L) {
                ((exp - prevExp).toDouble() / prevExp.toDouble()) * 100.0
            } else null
            val incChange = if (prevInc > 0L) {
                ((inc - prevInc).toDouble() / prevInc.toDouble()) * 100.0
            } else null

            YearlyComparisonPoint(
                year = yr,
                totalIncome = inc,
                totalExpense = exp,
                netSavings = net,
                savingsRatePercent = sRate,
                expenseChangePercent = expChange,
                incomeChangePercent = incChange
            )
        }

        val daysElapsed = DateTimeHelper.daysElapsedInMonth(filters.monthKey)
        val avgDaily = if (monthlyExpense > 0L) monthlyExpense / daysElapsed else 0L
        val savingsRate = if (monthlyIncome > 0L) {
            (((monthlyIncome - monthlyExpense).toDouble() / monthlyIncome.toDouble()) * 100.0).toInt()
        } else null

        val spentMap = expenseByCategoryKey.mapValues { (_, list) -> list.sumOf { it.amount } }
        val budgetItems = data.monthBudgets
            .map { budget ->
                BudgetProgressItem(
                    budget = budget,
                    category = CategoryCatalog.find(budget.categoryKey),
                    spentAmount = spentMap[budget.categoryKey] ?: 0L
                )
            }
            .sortedByDescending { it.rawRatio }

        VlynciaUiState(
            selectedMonthKey = filters.monthKey,
            selectedAnalyticsYear = filters.analyticsYear,
            isBalanceHidden = filters.isBalanceHidden,
            wallets = effectiveWallets,
            bankWallets = bankWallets,
            totalBalance = totalBalance,
            totalBankBalance = totalBankBalance,
            totalMonthlyAdminFees = totalMonthlyAdminFees,
            monthlyIncome = monthlyIncome,
            monthlyExpense = monthlyExpense,
            recentTransactions = data.monthTxs.take(5),
            allTransactions = data.allTxs,
            searchQuery = filters.searchQuery,
            selectedTypeFilter = filters.typeFilter,
            selectedWalletFilterId = filters.walletFilterId,
            groupedFilteredTransactions = grouped,
            expenseBreakdown = expenseBreakdown,
            incomeBreakdown = incomeBreakdown,
            sixMonthTrend = sixMonthTrend,
            yearlyMonthlyTrend = yearlyMonthlyTrend,
            avgMonthlyExpense = avgMonthlyExpense,
            activeExpenseMonthsCount = activeExpenseMonths.size,
            highestExpenseMonth = highestExpenseMonth,
            selectedComparisonYears = sortedSelectedYears,
            yearlyComparison = yearlyComparison,
            avgDailyExpense = avgDaily,
            savingsRatePercent = savingsRate,
            budgetItems = budgetItems,
            totalBudgetLimit = budgetItems.sumOf { it.budget.limitAmount },
            totalBudgetSpent = budgetItems.sumOf { it.spentAmount },
            savingsGoals = data.goals,
            totalGoalsSaved = data.goals.sumOf { it.currentAmount },
            totalGoalsTarget = data.goals.sumOf { it.targetAmount }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VlynciaUiState()
    )

    fun checkDueBankAdminFees() {
        viewModelScope.launch {
            val deductedCount = repository.processDueBankAdminFees()
            if (deductedCount > 0) {
                _snackbarMessages.tryEmit(
                    "$deductedCount potongan biaya admin bulanan kartu bank otomatis dicatat"
                )
            }
        }
    }

    fun deductAdminFeeManually(walletId: Long) {
        viewModelScope.launch {
            when (val result = repository.deductAdminFeeManually(walletId)) {
                is AdminFeeDeductionResult.Success -> {
                    _snackbarMessages.tryEmit(
                        "Biaya admin ${CurrencyFormatter.formatRupiah(result.amount)} dicatat untuk ${result.cardTitle}"
                    )
                }
                is AdminFeeDeductionResult.AlreadyDeductedThisMonth -> {
                    _snackbarMessages.tryEmit(
                        "Biaya admin ${result.cardTitle} sudah terpotong di bulan ini"
                    )
                }
                is AdminFeeDeductionResult.NoFeeConfigured -> {
                    _snackbarMessages.tryEmit(
                        "${result.cardTitle} bebas biaya admin (Rp 0)"
                    )
                }
                AdminFeeDeductionResult.WalletNotFound -> {
                    _snackbarMessages.tryEmit("Kartu bank tidak ditemukan")
                }
            }
        }
    }

    fun shiftMonth(delta: Int) {
        _selectedMonthKey.value = DateTimeHelper.shiftMonthKey(_selectedMonthKey.value, delta)
    }

    fun shiftAnalyticsYear(delta: Int) {
        _selectedAnalyticsYear.value = (_selectedAnalyticsYear.value + delta).coerceIn(2000, 2100)
    }

    fun selectAnalyticsYear(year: Int) {
        _selectedAnalyticsYear.value = year.coerceIn(2000, 2100)
    }

    fun toggleComparisonYear(year: Int) {
        val clamped = year.coerceIn(2000, 2100)
        val current = _selectedComparisonYears.value
        if (clamped in current) {
            if (current.size > 1) {
                _selectedComparisonYears.value = current - clamped
            }
        } else {
            _selectedComparisonYears.value = current + clamped
        }
    }

    fun setComparisonYears(years: Set<Int>) {
        val valid = years.map { it.coerceIn(2000, 2100) }.toSet()
        if (valid.isNotEmpty()) {
            _selectedComparisonYears.value = valid
        }
    }

    fun togglePrivacy() {
        _isBalanceHidden.value = !_isBalanceHidden.value
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTypeFilter(type: TransactionType?) {
        _selectedTypeFilter.value = type
    }

    fun selectWalletFilter(walletId: Long?) {
        _selectedWalletFilterId.value = walletId
    }

    fun showSnackbar(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    fun saveTransaction(
        existingId: Long,
        type: TransactionType,
        amount: Long,
        categoryKey: String,
        customCategoryName: String = "",
        walletId: Long,
        destinationWalletId: Long?,
        recipientProvider: String = "",
        recipientAccountNumber: String = "",
        recipientName: String = "",
        adminFee: Long = 0L,
        note: String,
        timestamp: Long
    ) {
        if (amount <= 0L) return
        viewModelScope.launch {
            val resolvedCategoryKey = if (type == TransactionType.TRANSFER) "transfer" else categoryKey
            val resolvedCustomCategory = if (type != TransactionType.TRANSFER && CategoryCatalog.isOtherCategory(resolvedCategoryKey)) {
                customCategoryName.trim()
            } else ""
            val resolvedAdminFee = if (type == TransactionType.TRANSFER) adminFee.coerceAtLeast(0L) else 0L
            val entity = TransactionEntity(
                id = existingId,
                type = type.name,
                amount = amount,
                categoryKey = resolvedCategoryKey,
                customCategoryName = resolvedCustomCategory,
                walletId = walletId,
                destinationWalletId = if (type == TransactionType.TRANSFER) destinationWalletId else null,
                recipientProvider = if (type == TransactionType.TRANSFER) recipientProvider.trim() else "",
                recipientAccountNumber = if (type == TransactionType.TRANSFER) recipientAccountNumber.trim() else "",
                recipientName = if (type == TransactionType.TRANSFER) recipientName.trim() else "",
                adminFee = resolvedAdminFee,
                note = note.trim(),
                timestamp = timestamp,
                monthKey = DateTimeHelper.monthKeyFromMillis(timestamp)
            )
            if (existingId == 0L) {
                repository.addTransaction(entity)
                _snackbarMessages.tryEmit("Transaksi berhasil dicatat & saldo diperbarui")
            } else {
                repository.updateTransaction(entity)
                _snackbarMessages.tryEmit("Transaksi berhasil diperbarui & saldo disesuaikan")
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            _snackbarMessages.tryEmit("Transaksi dihapus & saldo disesuaikan")
        }
    }

    fun saveWallet(
        existingId: Long,
        name: String,
        type: WalletType,
        balance: Long,
        accentHex: Long,
        iconKey: String = type.defaultIconKey,
        accountNumber: String = "",
        cardPresetId: String = "",
        cardName: String = "",
        cardNetwork: String = "",
        cardHolderName: String = "",
        monthlyAdminFee: Long = 0L,
        autoDeductAdminFee: Boolean = false,
        adminFeeDeductionDay: Int = 28,
        lastAdminFeeDeductedPeriod: String = "",
        cardThemeKey: String = ""
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val isBank = type == WalletType.BANK
            val entity = WalletEntity(
                id = existingId,
                name = trimmed,
                type = type.name,
                balance = balance,
                initialBalance = balance,
                accentHex = accentHex,
                iconKey = iconKey.ifBlank { type.defaultIconKey },
                accountNumber = accountNumber.trim(),
                cardPresetId = if (isBank) cardPresetId.trim() else "",
                cardName = if (isBank) cardName.trim() else "",
                cardNetwork = if (isBank) cardNetwork.trim() else "",
                cardHolderName = if (isBank) cardHolderName.trim() else "",
                monthlyAdminFee = if (isBank) monthlyAdminFee.coerceAtLeast(0L) else 0L,
                autoDeductAdminFee = isBank && autoDeductAdminFee && monthlyAdminFee > 0L,
                adminFeeDeductionDay = if (isBank) adminFeeDeductionDay.coerceIn(1, 31) else 28,
                lastAdminFeeDeductedPeriod = if (isBank) lastAdminFeeDeductedPeriod.trim() else "",
                cardThemeKey = if (isBank) cardThemeKey.trim() else ""
            )
            repository.upsertWallet(entity, desiredCurrentBalance = balance)
            val deductedCount = if (isBank) repository.processDueBankAdminFees() else 0
            val baseMsg = if (existingId == 0L) "Dompet \"$trimmed\" ditambahkan" else "Dompet \"$trimmed\" diperbarui"
            _snackbarMessages.tryEmit(
                if (deductedCount > 0) "$baseMsg • Biaya admin bulan ini dicatat" else baseMsg
            )
        }
    }

    fun deleteWallet(wallet: WalletEntity) {
        viewModelScope.launch {
            val deleted = repository.deleteWallet(wallet.id)
            if (deleted) {
                if (_selectedWalletFilterId.value == wallet.id) {
                    _selectedWalletFilterId.value = null
                }
                _snackbarMessages.tryEmit("Dompet \"${wallet.name}\" dihapus")
            } else {
                _snackbarMessages.tryEmit("Minimal harus ada 1 dompet aktif")
            }
        }
    }

    fun saveBudget(categoryKey: String, limitAmount: Long) {
        if (limitAmount <= 0L) return
        viewModelScope.launch {
            repository.upsertBudget(
                categoryKey = categoryKey,
                monthKey = _selectedMonthKey.value,
                limitAmount = limitAmount
            )
            _snackbarMessages.tryEmit("Anggaran ${CategoryCatalog.find(categoryKey).label} disimpan")
        }
    }

    fun deleteBudget(budgetId: Long) {
        viewModelScope.launch {
            repository.deleteBudget(budgetId)
            _snackbarMessages.tryEmit("Anggaran dihapus")
        }
    }

    fun saveSavingsGoal(
        existingId: Long,
        name: String,
        targetAmount: Long,
        currentAmount: Long,
        targetDateMillis: Long?,
        iconKey: String,
        accentHex: Long,
        photoUri: String? = null
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || targetAmount <= 0L) return
        viewModelScope.launch {
            repository.upsertSavingsGoal(
                SavingsGoalEntity(
                    id = existingId,
                    name = trimmed,
                    targetAmount = targetAmount,
                    currentAmount = currentAmount.coerceAtLeast(0L),
                    targetDateMillis = targetDateMillis,
                    iconKey = iconKey,
                    accentHex = accentHex,
                    photoUri = photoUri
                )
            )
            _snackbarMessages.tryEmit(
                if (existingId == 0L) "Target tabungan \"$trimmed\" dibuat" else "Target tabungan diperbarui"
            )
        }
    }

    fun updateGoalPhoto(goal: SavingsGoalEntity, photoUri: String?) {
        viewModelScope.launch {
            repository.upsertSavingsGoal(goal.copy(photoUri = photoUri))
            _snackbarMessages.tryEmit(
                if (photoUri != null) "Foto target \"${goal.name}\" diperbarui" else "Foto target dihapus"
            )
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(goal.id)
            _snackbarMessages.tryEmit("Target \"${goal.name}\" dihapus")
        }
    }

    fun depositToGoal(goal: SavingsGoalEntity, amount: Long, sourceWalletId: Long?) {
        if (amount <= 0L) return
        viewModelScope.launch {
            repository.depositToGoal(goal.id, amount, sourceWalletId)
            _snackbarMessages.tryEmit("Berhasil setor ke target \"${goal.name}\"")
        }
    }

    private data class BaseFilterSnapshot(
        val monthKey: String,
        val analyticsYear: Int,
        val comparisonYears: Set<Int>,
        val isBalanceHidden: Boolean
    )

    private data class CoreDataSnapshot(
        val wallets: List<WalletEntity>,
        val monthTxs: List<TransactionEntity>,
        val monthBudgets: List<BudgetEntity>,
        val goals: List<SavingsGoalEntity>,
        val allTxs: List<TransactionEntity>
    )

    companion object {
        fun factory(repository: MoneyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return VlynciaViewModel(repository) as T
                }
            }
    }
}
