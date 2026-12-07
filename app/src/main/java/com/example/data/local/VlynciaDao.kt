package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BudgetEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VlynciaDao {

    // --- Wallets ---
    @Query("SELECT * FROM wallets ORDER BY id ASC")
    fun observeWallets(): Flow<List<WalletEntity>>

    @Query("SELECT COUNT(*) FROM wallets")
    suspend fun getWalletCount(): Int

    @Query("SELECT * FROM wallets ORDER BY id ASC")
    suspend fun getAllWallets(): List<WalletEntity>

    @Query("SELECT * FROM wallets WHERE id = :walletId LIMIT 1")
    suspend fun getWalletById(walletId: Long): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallet(wallet: WalletEntity): Long

    @Update
    suspend fun updateWallet(wallet: WalletEntity)

    @Query("UPDATE wallets SET balance = :newBalance WHERE id = :walletId")
    suspend fun setWalletBalance(walletId: Long, newBalance: Long)

    @Query("UPDATE wallets SET balance = balance + :delta WHERE id = :walletId")
    suspend fun adjustWalletBalance(walletId: Long, delta: Long)

    @Query("DELETE FROM wallets WHERE id = :walletId")
    suspend fun deleteWalletById(walletId: Long)

    // --- Transactions ---
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC, id DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC, id DESC")
    suspend fun getAllTransactions(): List<TransactionEntity>

    @Query("SELECT COUNT(*) FROM transactions WHERE walletId = :walletId AND categoryKey = 'bank_admin' AND monthKey = :monthKey")
    suspend fun countAdminFeeTransactionsForPeriod(walletId: Long, monthKey: String): Int

    @Query("SELECT * FROM transactions WHERE monthKey = :monthKey ORDER BY timestamp DESC, id DESC")
    fun observeTransactionsForMonth(monthKey: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE monthKey IN (:monthKeys) ORDER BY timestamp DESC")
    fun observeTransactionsForMonths(monthKeys: List<String>): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)

    // --- Budgets ---
    @Query("SELECT * FROM budgets WHERE monthKey = :monthKey ORDER BY id ASC")
    fun observeBudgetsForMonth(monthKey: String): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE categoryKey = :categoryKey AND monthKey = :monthKey LIMIT 1")
    suspend fun findBudget(categoryKey: String, monthKey: String): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity): Long

    @Update
    suspend fun updateBudget(budget: BudgetEntity)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteBudgetById(id: Long)

    // --- Savings Goals ---
    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC, id DESC")
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE id = :id LIMIT 1")
    suspend fun getSavingsGoalById(id: Long): SavingsGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(goal: SavingsGoalEntity): Long

    @Update
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity)

    @Query("UPDATE savings_goals SET currentAmount = MAX(0, currentAmount + :delta) WHERE id = :goalId")
    suspend fun adjustSavingsGoalAmount(goalId: Long, delta: Long)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteSavingsGoalById(id: Long)
}
