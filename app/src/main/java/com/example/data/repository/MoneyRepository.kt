package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.VlynciaDatabase
import com.example.data.model.BudgetEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.util.DateTimeHelper
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

/**
 * Pure single-source-of-truth calculator for wallet balances and cashflow amounts.
 * Links transactions strictly by walletId (never by wallet or bank name) so Tunai,
 * Bank, and E-Wallet balances stay 100% synchronized across all operations.
 */
object WalletBalanceCalculator {

    fun computeTransactionDeltasByWallet(transactions: List<TransactionEntity>): Map<Long, Long> {
        val deltas = HashMap<Long, Long>()
        for (tx in transactions) {
            when (tx.transactionType) {
                TransactionType.INCOME -> {
                    deltas[tx.walletId] = (deltas[tx.walletId] ?: 0L) + tx.amount
                }
                TransactionType.EXPENSE -> {
                    deltas[tx.walletId] = (deltas[tx.walletId] ?: 0L) - tx.amount
                }
                TransactionType.TRANSFER -> {
                    val fee = tx.adminFee.coerceAtLeast(0L)
                    deltas[tx.walletId] = (deltas[tx.walletId] ?: 0L) - (tx.amount + fee)
                    val destId = tx.destinationWalletId
                    if (destId != null && destId != tx.walletId) {
                        deltas[destId] = (deltas[destId] ?: 0L) + tx.amount
                    }
                }
            }
        }
        return deltas
    }

    fun recomputeWallets(
        wallets: List<WalletEntity>,
        transactions: List<TransactionEntity>
    ): List<WalletEntity> {
        val deltas = computeTransactionDeltasByWallet(transactions)
        return wallets.map { wallet ->
            val computedBalance = wallet.initialBalance + (deltas[wallet.id] ?: 0L)
            if (wallet.balance == computedBalance) wallet else wallet.copy(balance = computedBalance)
        }
    }

    /**
     * Transfer principal NEVER counts as income.
     */
    fun effectiveIncomeAmount(tx: TransactionEntity): Long =
        if (tx.transactionType == TransactionType.INCOME) tx.amount else 0L

    /**
     * Transfer principal NEVER counts as expense; only external transfer admin fee (> 0) counts.
     * Auto-deducted bank admin fees are regular EXPENSE transactions (categoryKey = "bank_admin")
     * and therefore automatically count as expense.
     */
    fun effectiveExpenseAmount(tx: TransactionEntity): Long = when (tx.transactionType) {
        TransactionType.EXPENSE -> tx.amount
        TransactionType.TRANSFER -> tx.adminFee.coerceAtLeast(0L)
        TransactionType.INCOME -> 0L
    }
}

sealed class AdminFeeDeductionResult {
    data class Success(val cardTitle: String, val amount: Long) : AdminFeeDeductionResult()
    data class AlreadyDeductedThisMonth(val cardTitle: String) : AdminFeeDeductionResult()
    data class NoFeeConfigured(val cardTitle: String) : AdminFeeDeductionResult()
    data object WalletNotFound : AdminFeeDeductionResult()
}

class MoneyRepository(private val database: VlynciaDatabase) {
    private val dao = database.vlynciaDao()

    val wallets: Flow<List<WalletEntity>> = dao.observeWallets()
    val allTransactions: Flow<List<TransactionEntity>> = dao.observeAllTransactions()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = dao.observeSavingsGoals()

    fun observeTransactionsForMonth(monthKey: String): Flow<List<TransactionEntity>> =
        dao.observeTransactionsForMonth(monthKey)

    fun observeTransactionsForMonths(monthKeys: List<String>): Flow<List<TransactionEntity>> =
        dao.observeTransactionsForMonths(monthKeys)

    fun observeBudgetsForMonth(monthKey: String): Flow<List<BudgetEntity>> =
        dao.observeBudgetsForMonth(monthKey)

    /**
     * Ensures starter empty wallets (Tunai, Rekening Bank, E-Wallet) exist on first launch
     * so users can immediately record transactions without setup friction.
     */
    suspend fun ensureStarterWallets() {
        database.withTransaction {
            if (dao.getWalletCount() == 0) {
                dao.insertWallet(
                    WalletEntity(
                        name = "Tunai",
                        type = WalletType.CASH.name,
                        balance = 0L,
                        initialBalance = 0L,
                        accentHex = 0xFFDC2645,
                        iconKey = WalletType.CASH.defaultIconKey
                    )
                )
                dao.insertWallet(
                    WalletEntity(
                        name = "Rekening Bank",
                        type = WalletType.BANK.name,
                        balance = 0L,
                        initialBalance = 0L,
                        accentHex = 0xFF38BDF8,
                        iconKey = WalletType.BANK.defaultIconKey
                    )
                )
                dao.insertWallet(
                    WalletEntity(
                        name = "E-Wallet",
                        type = WalletType.EWALLET.name,
                        balance = 0L,
                        initialBalance = 0L,
                        accentHex = 0xFF22C58B,
                        iconKey = WalletType.EWALLET.defaultIconKey
                    )
                )
            }
        }
    }

    /**
     * Reconciles persisted wallet balances in SQLite against initialBalance + allTransactions.
     */
    suspend fun reconcileAllWalletBalances() {
        database.withTransaction {
            reconcileAllWalletBalancesInternal()
        }
    }

    private suspend fun reconcileAllWalletBalancesInternal() {
        val wallets = dao.getAllWallets()
        val transactions = dao.getAllTransactions()
        val deltas = WalletBalanceCalculator.computeTransactionDeltasByWallet(transactions)
        for (wallet in wallets) {
            val expectedBalance = wallet.initialBalance + (deltas[wallet.id] ?: 0L)
            if (wallet.balance != expectedBalance) {
                dao.setWalletBalance(wallet.id, expectedBalance)
            }
        }
    }

    suspend fun addTransaction(transaction: TransactionEntity) {
        database.withTransaction {
            dao.insertTransaction(transaction)
            reconcileAllWalletBalancesInternal()
        }
    }

    suspend fun updateTransaction(updated: TransactionEntity) {
        database.withTransaction {
            dao.updateTransaction(updated)
            reconcileAllWalletBalancesInternal()
        }
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        database.withTransaction {
            val existing = dao.getTransactionById(transaction.id) ?: return@withTransaction
            dao.deleteTransactionById(existing.id)
            reconcileAllWalletBalancesInternal()
        }
    }

    /**
     * Inserts or updates a wallet while preserving single-source-of-truth balance math:
     * when the user edits a wallet's current balance, initialBalance is adjusted so that
     * initialBalance + existingTransactionDelta == desiredCurrentBalance.
     */
    suspend fun upsertWallet(wallet: WalletEntity, desiredCurrentBalance: Long = wallet.balance) {
        database.withTransaction {
            if (wallet.id == 0L) {
                dao.insertWallet(
                    wallet.copy(
                        balance = desiredCurrentBalance,
                        initialBalance = desiredCurrentBalance
                    )
                )
            } else {
                val allTransactions = dao.getAllTransactions()
                val deltas = WalletBalanceCalculator.computeTransactionDeltasByWallet(allTransactions)
                val txDelta = deltas[wallet.id] ?: 0L
                val newInitialBalance = desiredCurrentBalance - txDelta
                dao.updateWallet(
                    wallet.copy(
                        balance = desiredCurrentBalance,
                        initialBalance = newInitialBalance
                    )
                )
            }
            reconcileAllWalletBalancesInternal()
        }
    }

    suspend fun deleteWallet(walletId: Long): Boolean {
        return database.withTransaction {
            if (dao.getWalletCount() <= 1) {
                return@withTransaction false
            }
            dao.deleteWalletById(walletId)
            reconcileAllWalletBalancesInternal()
            true
        }
    }

    /**
     * Offline auto monthly admin-fee engine for Indonesian bank debit cards.
     * Runs strictly in local device timezone with double-layer anti-duplicate protection:
     * 1. wallet.lastAdminFeeDeductedPeriod < currentPeriod
     * 2. dao.countAdminFeeTransactionsForPeriod(wallet.id, currentPeriod) == 0
     *
     * @return Number of cards that were automatically deducted in this pass.
     */
    suspend fun processDueBankAdminFees(): Int {
        val now = Calendar.getInstance()
        val nowYear = now.get(Calendar.YEAR)
        val nowMonth = now.get(Calendar.MONTH) + 1
        val nowDay = now.get(Calendar.DAY_OF_MONTH)
        val currentPeriod = DateTimeHelper.monthKeyOf(nowYear, nowMonth)

        return database.withTransaction {
            val wallets = dao.getAllWallets()
            var deductedCount = 0

            for (wallet in wallets) {
                if (wallet.walletType != WalletType.BANK) continue
                if (!wallet.autoDeductAdminFee || wallet.monthlyAdminFee <= 0L) continue

                val effectiveDay = DateTimeHelper.effectiveDeductionDay(
                    year = nowYear,
                    month = nowMonth,
                    configuredDay = wallet.adminFeeDeductionDay
                )
                if (nowDay < effectiveDay) continue

                if (wallet.lastAdminFeeDeductedPeriod.isNotBlank() &&
                    wallet.lastAdminFeeDeductedPeriod >= currentPeriod
                ) {
                    continue
                }

                val existingCount = dao.countAdminFeeTransactionsForPeriod(wallet.id, currentPeriod)
                if (existingCount > 0) {
                    // Transaction already recorded for this period; sync marker without duplicating.
                    dao.updateWallet(wallet.copy(lastAdminFeeDeductedPeriod = currentPeriod))
                    continue
                }

                val txTimestamp = DateTimeHelper.localMillisForDate(
                    year = nowYear,
                    month = nowMonth,
                    day = wallet.adminFeeDeductionDay,
                    hour = 9,
                    minute = 0
                )
                val adminTx = TransactionEntity(
                    type = TransactionType.EXPENSE.name,
                    amount = wallet.monthlyAdminFee,
                    categoryKey = "bank_admin",
                    walletId = wallet.id,
                    note = "Biaya Admin Bulanan - ${wallet.displayCardTitle()}",
                    timestamp = txTimestamp,
                    monthKey = currentPeriod
                )
                dao.insertTransaction(adminTx)
                dao.updateWallet(wallet.copy(lastAdminFeeDeductedPeriod = currentPeriod))
                deductedCount++
            }

            if (deductedCount > 0) {
                reconcileAllWalletBalancesInternal()
            }
            deductedCount
        }
    }

    /**
     * Manual trigger from Card Detail Sheet ("Catat Potongan Admin Sekarang").
     * Still prevents duplicate deductions within the same calendar month.
     */
    suspend fun deductAdminFeeManually(walletId: Long): AdminFeeDeductionResult {
        val now = Calendar.getInstance()
        val nowYear = now.get(Calendar.YEAR)
        val nowMonth = now.get(Calendar.MONTH) + 1
        val currentPeriod = DateTimeHelper.monthKeyOf(nowYear, nowMonth)

        return database.withTransaction {
            val wallet = dao.getWalletById(walletId) ?: return@withTransaction AdminFeeDeductionResult.WalletNotFound
            val title = wallet.displayCardTitle()
            if (wallet.monthlyAdminFee <= 0L) {
                return@withTransaction AdminFeeDeductionResult.NoFeeConfigured(title)
            }

            val existingCount = dao.countAdminFeeTransactionsForPeriod(wallet.id, currentPeriod)
            if (existingCount > 0) {
                if (wallet.lastAdminFeeDeductedPeriod < currentPeriod) {
                    dao.updateWallet(wallet.copy(lastAdminFeeDeductedPeriod = currentPeriod))
                }
                return@withTransaction AdminFeeDeductionResult.AlreadyDeductedThisMonth(title)
            }

            val nowMillis = System.currentTimeMillis()
            val adminTx = TransactionEntity(
                type = TransactionType.EXPENSE.name,
                amount = wallet.monthlyAdminFee,
                categoryKey = "bank_admin",
                walletId = wallet.id,
                note = "Biaya Admin Bulanan - $title",
                timestamp = nowMillis,
                monthKey = currentPeriod
            )
            dao.insertTransaction(adminTx)
            val nextPeriodMarker = if (wallet.lastAdminFeeDeductedPeriod > currentPeriod) {
                wallet.lastAdminFeeDeductedPeriod
            } else {
                currentPeriod
            }
            dao.updateWallet(wallet.copy(lastAdminFeeDeductedPeriod = nextPeriodMarker))
            reconcileAllWalletBalancesInternal()
            AdminFeeDeductionResult.Success(title, wallet.monthlyAdminFee)
        }
    }

    suspend fun upsertBudget(categoryKey: String, monthKey: String, limitAmount: Long) {
        database.withTransaction {
            val existing = dao.findBudget(categoryKey, monthKey)
            if (existing != null) {
                dao.updateBudget(existing.copy(limitAmount = limitAmount))
            } else {
                dao.insertBudget(
                    BudgetEntity(
                        categoryKey = categoryKey,
                        monthKey = monthKey,
                        limitAmount = limitAmount
                    )
                )
            }
        }
    }

    suspend fun deleteBudget(budgetId: Long) {
        dao.deleteBudgetById(budgetId)
    }

    suspend fun upsertSavingsGoal(goal: SavingsGoalEntity) {
        database.withTransaction {
            if (goal.id == 0L) {
                dao.insertSavingsGoal(goal)
            } else {
                dao.updateSavingsGoal(goal)
            }
        }
    }

    suspend fun deleteSavingsGoal(goalId: Long) {
        dao.deleteSavingsGoalById(goalId)
    }

    suspend fun depositToGoal(
        goalId: Long,
        amount: Long,
        sourceWalletId: Long?
    ) {
        if (amount <= 0L) return
        database.withTransaction {
            val goal = dao.getSavingsGoalById(goalId) ?: return@withTransaction
            dao.adjustSavingsGoalAmount(goalId, amount)
            if (sourceWalletId != null) {
                val now = System.currentTimeMillis()
                val tx = TransactionEntity(
                    type = TransactionType.EXPENSE.name,
                    amount = amount,
                    categoryKey = "savings",
                    walletId = sourceWalletId,
                    note = "Setor target: ${goal.name}",
                    timestamp = now,
                    monthKey = DateTimeHelper.monthKeyFromMillis(now)
                )
                dao.insertTransaction(tx)
                reconcileAllWalletBalancesInternal()
            }
        }
    }
}
