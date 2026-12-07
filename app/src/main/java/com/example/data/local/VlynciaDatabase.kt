package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.BudgetEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity

@Database(
    entities = [
        WalletEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class VlynciaDatabase : RoomDatabase() {
    abstract fun vlynciaDao(): VlynciaDao

    companion object {
        @Volatile
        private var INSTANCE: VlynciaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE savings_goals ADD COLUMN photoUri TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE wallets ADD COLUMN accountNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transactions ADD COLUMN recipientProvider TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transactions ADD COLUMN recipientAccountNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transactions ADD COLUMN recipientName TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN customCategoryName TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN adminFee INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE wallets ADD COLUMN initialBalance INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE wallets ADD COLUMN cardPresetId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE wallets ADD COLUMN cardName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE wallets ADD COLUMN cardNetwork TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE wallets ADD COLUMN cardHolderName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE wallets ADD COLUMN monthlyAdminFee INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE wallets ADD COLUMN autoDeductAdminFee INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE wallets ADD COLUMN adminFeeDeductionDay INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE wallets ADD COLUMN lastAdminFeeDeductedPeriod TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE wallets ADD COLUMN cardThemeKey TEXT NOT NULL DEFAULT ''")
                // Preserve existing wallet balances accurately by back-calculating initialBalance
                db.execSQL(
                    """
                    UPDATE wallets SET initialBalance = balance
                      - COALESCE((SELECT SUM(amount) FROM transactions WHERE type = 'INCOME' AND walletId = wallets.id), 0)
                      + COALESCE((SELECT SUM(amount) FROM transactions WHERE type = 'EXPENSE' AND walletId = wallets.id), 0)
                      + COALESCE((SELECT SUM(amount + adminFee) FROM transactions WHERE type = 'TRANSFER' AND walletId = wallets.id), 0)
                      - COALESCE((SELECT SUM(amount) FROM transactions WHERE type = 'TRANSFER' AND destinationWalletId = wallets.id AND destinationWalletId != walletId), 0)
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): VlynciaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VlynciaDatabase::class.java,
                    "vlyncia_money_tracker.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
