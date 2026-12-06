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
                        accentHex = 0xFFDC2645,
                        iconKey = WalletType.CASH.defaultIconKey
                    )
                )
                dao.insertWallet(
                    WalletEntity(
                        name = "Rekening Bank",
                        type = WalletType.BANK.name,
                        balance = 0L,
                        accentHex = 0xFF38BDF8,
                        iconKey = WalletType.BANK.defaultIconKey
                    )
                )
                dao.insertWallet(
                    WalletEntity(
                        name = "E-Wallet",
                        type = WalletType.EWALLET.name,
                        balance = 0L,
                        accentHex = 0xFF22C58B,
                        iconKey = WalletType.EWALLET.defaultIconKey
                    )
                )
            }
        }
    }

    suspend fun addTransaction(transaction: TransactionEntity) {
        database.withTransaction {
            dao.insertTransaction(transaction)
            applyBalanceEffect(transaction, multiplier = 1L)
        }
    }

    suspend fun updateTransaction(updated: TransactionEntity) {
        database.withTransaction {
            val existing = dao.getTransactionById(updated.id)
            if (existing != null) {
                applyBalanceEffect(existing, multiplier = -1L)
            }
            dao.updateTransaction(updated)
            applyBalanceEffect(updated, multiplier = 1L)
        }
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        database.withTransaction {
            val existing = dao.getTransactionById(transaction.id) ?: return@withTransaction
            applyBalanceEffect(existing, multiplier = -1L)
            dao.deleteTransactionById(existing.id)
        }
    }

    private suspend fun applyBalanceEffect(tx: TransactionEntity, multiplier: Long) {
        when (tx.transactionType) {
            TransactionType.INCOME -> {
                dao.adjustWalletBalance(tx.walletId, tx.amount * multiplier)
            }
            TransactionType.EXPENSE -> {
                dao.adjustWalletBalance(tx.walletId, -tx.amount * multiplier)
            }
            TransactionType.TRANSFER -> {
                dao.adjustWalletBalance(tx.walletId, -tx.amount * multiplier)
                val destId = tx.destinationWalletId
                if (destId != null && destId != tx.walletId) {
                    dao.adjustWalletBalance(destId, tx.amount * multiplier)
                }
            }
        }
    }

    suspend fun upsertWallet(wallet: WalletEntity) {
        database.withTransaction {
            if (wallet.id == 0L) {
                dao.insertWallet(wallet)
            } else {
                dao.updateWallet(wallet)
            }
        }
    }

    suspend fun deleteWallet(walletId: Long): Boolean {
        return database.withTransaction {
            if (dao.getWalletCount() <= 1) {
                return@withTransaction false
            }
            dao.deleteWalletById(walletId)
            true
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
                dao.adjustWalletBalance(sourceWalletId, -amount)
            }
        }
    }
}
