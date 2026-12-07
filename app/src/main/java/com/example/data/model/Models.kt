package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Commute
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class WalletType(val label: String, val defaultIconKey: String) {
    CASH("Tunai", "wallet_cash"),
    BANK("Rekening Bank", "wallet_bank"),
    EWALLET("E-Wallet", "wallet_ewallet")
}

enum class TransactionType(val label: String) {
    EXPENSE("Pengeluaran"),
    INCOME("Pemasukan"),
    TRANSFER("Transfer")
}

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // WalletType.name
    val balance: Long = 0L,
    val initialBalance: Long = 0L,
    val accentHex: Long = 0xFFDC2645,
    val iconKey: String = "wallet_cash",
    val accountNumber: String = "",
    val cardPresetId: String = "",
    val cardName: String = "",
    val cardNetwork: String = "", // GPN, Mastercard, Visa, or ""
    val cardHolderName: String = "",
    val monthlyAdminFee: Long = 0L,
    val autoDeductAdminFee: Boolean = false,
    val adminFeeDeductionDay: Int = 1, // 1..28 or 31 for Akhir Bulan
    val lastAdminFeeDeductedPeriod: String = "", // YYYY-MM
    val cardThemeKey: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val walletType: WalletType
        get() = WalletType.entries.firstOrNull { it.name == type } ?: WalletType.CASH

    fun displayCardTitle(): String {
        val base = cardName.trim().ifEmpty { name.trim() }
        val net = cardNetwork.trim()
        return if (net.isNotEmpty() && !net.equals("Lainnya", ignoreCase = true) && !base.contains(net, ignoreCase = true)) {
            "$base • $net"
        } else {
            base
        }
    }
}

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["monthKey"]),
        Index(value = ["walletId"]),
        Index(value = ["timestamp"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // TransactionType.name
    val amount: Long,
    val categoryKey: String,
    val customCategoryName: String = "",
    val walletId: Long,
    val destinationWalletId: Long? = null,
    val recipientProvider: String = "",
    val recipientAccountNumber: String = "",
    val recipientName: String = "",
    val adminFee: Long = 0L,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val monthKey: String // YYYY-MM
) {
    val transactionType: TransactionType
        get() = TransactionType.entries.firstOrNull { it.name == type } ?: TransactionType.EXPENSE

    fun displayCategoryLabel(): String {
        if (CategoryCatalog.isOtherCategory(categoryKey) && customCategoryName.isNotBlank()) {
            return customCategoryName.trim()
        }
        return CategoryCatalog.find(categoryKey).label
    }
}

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["categoryKey", "monthKey"], unique = true)]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryKey: String,
    val monthKey: String, // YYYY-MM
    val limitAmount: Long
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Long,
    val currentAmount: Long = 0L,
    val targetDateMillis: Long? = null,
    val iconKey: String = "goal_savings",
    val accentHex: Long = 0xFFFF3B5C,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class CategoryMeta(
    val key: String,
    val label: String,
    val type: TransactionType,
    val icon: ImageVector,
    val color: Color
)

object CategoryCatalog {
    val expenseCategories: List<CategoryMeta> = listOf(
        CategoryMeta("food", "Makan & Minum", TransactionType.EXPENSE, Icons.Rounded.Restaurant, Color(0xFFF43F5E)),
        CategoryMeta("coffee", "Kopi & Jajan", TransactionType.EXPENSE, Icons.Rounded.LocalCafe, Color(0xFFFB7185)),
        CategoryMeta("transport", "Transportasi", TransactionType.EXPENSE, Icons.Rounded.Commute, Color(0xFF38BDF8)),
        CategoryMeta("shopping", "Belanja", TransactionType.EXPENSE, Icons.Rounded.ShoppingBag, Color(0xFFA855F7)),
        CategoryMeta("bills", "Tagihan & Utilitas", TransactionType.EXPENSE, Icons.Rounded.ReceiptLong, Color(0xFFF59E0B)),
        CategoryMeta("entertainment", "Hiburan", TransactionType.EXPENSE, Icons.Rounded.Movie, Color(0xFFEC4899)),
        CategoryMeta("health", "Kesehatan", TransactionType.EXPENSE, Icons.Rounded.HealthAndSafety, Color(0xFF10B981)),
        CategoryMeta("education", "Pendidikan", TransactionType.EXPENSE, Icons.Rounded.School, Color(0xFF6366F1)),
        CategoryMeta("housing", "Tempat Tinggal", TransactionType.EXPENSE, Icons.Rounded.Home, Color(0xFF14B8A6)),
        CategoryMeta("fashion", "Gaya & Pakaian", TransactionType.EXPENSE, Icons.Rounded.Checkroom, Color(0xFFD946EF)),
        CategoryMeta("savings", "Setor Tabungan", TransactionType.EXPENSE, Icons.Rounded.Savings, Color(0xFF22C58B)),
        CategoryMeta("bank_admin", "Biaya Admin Bank", TransactionType.EXPENSE, Icons.Rounded.AccountBalance, Color(0xFF64748B)),
        CategoryMeta("other_expense", "Lainnya", TransactionType.EXPENSE, Icons.Rounded.MoreHoriz, Color(0xFF94A3B8))
    )

    val incomeCategories: List<CategoryMeta> = listOf(
        CategoryMeta("salary", "Gaji Bulanan", TransactionType.INCOME, Icons.Rounded.Payments, Color(0xFF22C58B)),
        CategoryMeta("freelance", "Freelance", TransactionType.INCOME, Icons.Rounded.Work, Color(0xFF34D399)),
        CategoryMeta("bonus", "Bonus & THR", TransactionType.INCOME, Icons.Rounded.CardGiftcard, Color(0xFFFBBF24)),
        CategoryMeta("investment", "Investasi", TransactionType.INCOME, Icons.Rounded.TrendingUp, Color(0xFF38BDF8)),
        CategoryMeta("other_income", "Lainnya", TransactionType.INCOME, Icons.Rounded.MoreHoriz, Color(0xFF94A3B8))
    )

    val transferCategory = CategoryMeta(
        key = "transfer",
        label = "Transfer Dompet",
        type = TransactionType.TRANSFER,
        icon = Icons.Rounded.SwapHoriz,
        color = Color(0xFFF59E0B)
    )

    private val byKey: Map<String, CategoryMeta> =
        (expenseCategories + incomeCategories + transferCategory).associateBy { it.key }

    fun isOtherCategory(key: String): Boolean =
        key == "other_expense" || key == "other_income"

    fun find(key: String): CategoryMeta =
        byKey[key] ?: expenseCategories.last()

    fun forType(type: TransactionType): List<CategoryMeta> = when (type) {
        TransactionType.EXPENSE -> expenseCategories
        TransactionType.INCOME -> incomeCategories
        TransactionType.TRANSFER -> listOf(transferCategory)
    }
}

object IconCatalog {
    fun walletIcon(key: String, type: WalletType): ImageVector = when (key) {
        "wallet_cash" -> Icons.Rounded.Payments
        "wallet_bank" -> Icons.Rounded.AccountBalance
        "wallet_ewallet" -> Icons.Rounded.Smartphone
        else -> when (type) {
            WalletType.CASH -> Icons.Rounded.AccountBalanceWallet
            WalletType.BANK -> Icons.Rounded.AccountBalance
            WalletType.EWALLET -> Icons.Rounded.Smartphone
        }
    }

    val goalIconOptions: List<Pair<String, ImageVector>> = listOf(
        "goal_savings" to Icons.Rounded.Savings,
        "goal_travel" to Icons.Rounded.FlightTakeoff,
        "goal_gadget" to Icons.Rounded.Devices,
        "goal_home" to Icons.Rounded.Home,
        "goal_education" to Icons.Rounded.School,
        "goal_gift" to Icons.Rounded.CardGiftcard
    )

    fun goalIcon(key: String): ImageVector =
        goalIconOptions.firstOrNull { it.first == key }?.second ?: Icons.Rounded.Savings

    val accentPalette: List<Long> = listOf(
        0xFFDC2645, // Velvet Crimson
        0xFF22C58B, // Emerald Mint
        0xFF38BDF8, // Sky Blue
        0xFFA855F7, // Royal Violet
        0xFFF59E0B, // Warm Amber
        0xFFEC4899  // Rose Magenta
    )
}
