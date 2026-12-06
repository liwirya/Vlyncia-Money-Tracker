package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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
    version = 1,
    exportSchema = false
)
abstract class VlynciaDatabase : RoomDatabase() {
    abstract fun vlynciaDao(): VlynciaDao

    companion object {
        @Volatile
        private var INSTANCE: VlynciaDatabase? = null

        fun getInstance(context: Context): VlynciaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VlynciaDatabase::class.java,
                    "vlyncia_money_tracker.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
