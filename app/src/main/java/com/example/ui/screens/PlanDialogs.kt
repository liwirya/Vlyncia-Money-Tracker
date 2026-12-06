package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CategoryCatalog
import com.example.data.model.IconCatalog
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.WalletEntity
import com.example.ui.BudgetProgressItem
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.ui.theme.SilverInk
import com.example.ui.theme.VelvetSurface
import com.example.util.CurrencyFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetEditorDialog(
    initialItem: BudgetProgressItem?,
    existingCategoryKeys: Set<String>,
    onDismiss: () -> Unit,
    onSave: (categoryKey: String, limitAmount: Long) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val expenseCategories = remember {
        CategoryCatalog.expenseCategories.filter { it.key != "savings" }
    }
    var selectedCategoryKey by remember(initialItem) {
        mutableStateOf(
            initialItem?.budget?.categoryKey
                ?: expenseCategories.firstOrNull { it.key !in existingCategoryKeys }?.key
                ?: expenseCategories.first().key
        )
    }
    var limitText by remember(initialItem) {
        mutableStateOf(
            if (initialItem != null && initialItem.budget.limitAmount > 0L) {
                CurrencyFormatter.formatInputGrouping(initialItem.budget.limitAmount.toString())
            } else ""
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    val quickPresets = remember {
        listOf(300_000L to "300rb", 500_000L to "500rb", 1_000_000L to "1 jt", 2_500_000L to "2,5 jt")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetSurface,
        titleContentColor = SilverInk,
        textContentColor = MoonlightSilver,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (initialItem == null) "Atur Anggaran Bulanan" else "Ubah Anggaran",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Kategori Pengeluaran",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSilver
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    expenseCategories.forEach { cat ->
                        val selected = selectedCategoryKey == cat.key
                        Surface(
                            onClick = { selectedCategoryKey = cat.key },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) cat.color.copy(alpha = 0.22f) else ElevatedSlate,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) cat.color else HairlineBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.label,
                                    tint = if (selected) cat.color else MutedSilver,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) SilverInk else MoonlightSilver
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = limitText,
                    onValueChange = {
                        limitText = CurrencyFormatter.formatInputGrouping(it)
                        errorText = null
                    },
                    label = { Text("Batas Bulanan (Rp)") },
                    prefix = { Text("Rp ", style = MonoBodyStyle, color = MoonlightSilver) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonGlow,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = CrimsonGlow,
                        cursorColor = CrimsonGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_limit_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPresets.forEach { (value, label) ->
                        Surface(
                            onClick = {
                                limitText = CurrencyFormatter.formatInputGrouping(value.toString())
                                errorText = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Text(
                                text = label,
                                style = MonoSmallStyle,
                                color = MoonlightSilver,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            Row {
                if (initialItem != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(initialItem.budget.id) },
                        modifier = Modifier.testTag("budget_delete_button")
                    ) {
                        Text(stringResource(R.string.action_delete), color = RoseExpense)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel), color = MutedSilver)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = CurrencyFormatter.parseRupiahInput(limitText)
                    if (parsed <= 0L) {
                        errorText = "Masukkan nominal batas > Rp 0"
                    } else {
                        onSave(selectedCategoryKey, parsed)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("budget_save_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    )
}

@Composable
fun SavingsGoalEditorDialog(
    initialGoal: SavingsGoalEntity?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        name: String,
        targetAmount: Long,
        currentAmount: Long,
        iconKey: String,
        accentHex: Long
    ) -> Unit,
    onDelete: ((SavingsGoalEntity) -> Unit)? = null
) {
    var name by remember(initialGoal) { mutableStateOf(initialGoal?.name ?: "") }
    var targetText by remember(initialGoal) {
        mutableStateOf(
            if (initialGoal != null && initialGoal.targetAmount > 0L) {
                CurrencyFormatter.formatInputGrouping(initialGoal.targetAmount.toString())
            } else ""
        )
    }
    var currentText by remember(initialGoal) {
        mutableStateOf(
            if (initialGoal != null && initialGoal.currentAmount > 0L) {
                CurrencyFormatter.formatInputGrouping(initialGoal.currentAmount.toString())
            } else ""
        )
    }
    var selectedIconKey by remember(initialGoal) {
        mutableStateOf(initialGoal?.iconKey ?: IconCatalog.goalIconOptions.first().first)
    }
    var selectedAccentHex by remember(initialGoal) {
        mutableLongStateOf(initialGoal?.accentHex ?: IconCatalog.accentPalette[1])
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetSurface,
        titleContentColor = SilverInk,
        textContentColor = MoonlightSilver,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (initialGoal == null) "Target Tabungan Baru" else "Ubah Target Tabungan",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorText = null
                    },
                    label = { Text("Nama Target (mis. Dana Darurat)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonGlow,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = CrimsonGlow,
                        cursorColor = CrimsonGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_name_input")
                )

                OutlinedTextField(
                    value = targetText,
                    onValueChange = {
                        targetText = CurrencyFormatter.formatInputGrouping(it)
                        errorText = null
                    },
                    label = { Text("Target Nominal (Rp)") },
                    prefix = { Text("Rp ", style = MonoBodyStyle, color = MoonlightSilver) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonGlow,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = CrimsonGlow,
                        cursorColor = CrimsonGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_target_input")
                )

                OutlinedTextField(
                    value = currentText,
                    onValueChange = { currentText = CurrencyFormatter.formatInputGrouping(it) },
                    label = { Text("Terkumpul Saat Ini (opsional)") },
                    prefix = { Text("Rp ", style = MonoBodyStyle, color = MoonlightSilver) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonGlow,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = CrimsonGlow,
                        cursorColor = CrimsonGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_current_input")
                )

                Text("Ikon", style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconCatalog.goalIconOptions.forEach { (key, icon) ->
                        val selected = selectedIconKey == key
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) CrimsonContainer else ElevatedSlate)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) CrimsonGlow else HairlineBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedIconKey = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) CrimsonGlow else MoonlightSilver,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Text("Warna", style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconCatalog.accentPalette.forEach { hex ->
                        val color = Color(hex)
                        val selected = selectedAccentHex == hex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 2.5.dp else 0.dp,
                                    color = if (selected) SilverInk else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedAccentHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = SilverInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (errorText != null) {
                    Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = RoseExpense)
                }
            }
        },
        dismissButton = {
            Row {
                if (initialGoal != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(initialGoal) },
                        modifier = Modifier.testTag("goal_delete_button")
                    ) {
                        Text(stringResource(R.string.action_delete), color = RoseExpense)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel), color = MutedSilver)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = CurrencyFormatter.parseRupiahInput(targetText)
                    val current = CurrencyFormatter.parseRupiahInput(currentText)
                    when {
                        name.trim().isEmpty() -> errorText = "Nama target wajib diisi"
                        target <= 0L -> errorText = "Target nominal harus > Rp 0"
                        else -> onSave(
                            initialGoal?.id ?: 0L,
                            name.trim(),
                            target,
                            current,
                            selectedIconKey,
                            selectedAccentHex
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("goal_save_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    )
}

@Composable
fun GoalDepositDialog(
    goal: SavingsGoalEntity,
    wallets: List<WalletEntity>,
    onDismiss: () -> Unit,
    onConfirmDeposit: (amount: Long, sourceWalletId: Long?) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var deductFromWallet by remember { mutableStateOf(wallets.isNotEmpty()) }
    var selectedWalletId by remember(wallets) { mutableLongStateOf(wallets.firstOrNull()?.id ?: 0L) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val remaining = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetSurface,
        titleContentColor = SilverInk,
        textContentColor = MoonlightSilver,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Setor ke ${goal.name}", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (remaining > 0L) {
                        "Sisa untuk mencapai target: ${CurrencyFormatter.formatRupiah(remaining)}"
                    } else {
                        "Target sudah tercapai! Anda tetap bisa menambah tabungan."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = CurrencyFormatter.formatInputGrouping(it)
                        errorText = null
                    },
                    label = { Text("Nominal Setoran (Rp)") },
                    prefix = { Text("Rp ", style = MonoBodyStyle, color = MoonlightSilver) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldIncome,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = EmeraldIncome,
                        cursorColor = EmeraldIncome
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_deposit_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(50_000L to "50rb", 100_000L to "100rb", 500_000L to "500rb").forEach { (amt, label) ->
                        Surface(
                            onClick = {
                                amountText = CurrencyFormatter.formatInputGrouping(amt.toString())
                                errorText = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Text(
                                text = label,
                                style = MonoSmallStyle,
                                color = MoonlightSilver,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (remaining > 0L) {
                        Surface(
                            onClick = {
                                amountText = CurrencyFormatter.formatInputGrouping(remaining.toString())
                                errorText = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldIncome.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, EmeraldIncome.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "Lunasi",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldIncome,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (wallets.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { deductFromWallet = !deductFromWallet }
                    ) {
                        Checkbox(
                            checked = deductFromWallet,
                            onCheckedChange = { deductFromWallet = it },
                            colors = CheckboxDefaults.colors(checkedColor = EmeraldIncome)
                        )
                        Text(
                            text = "Potong dari saldo dompet & catat transaksi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )
                    }

                    if (deductFromWallet) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            wallets.forEach { wallet ->
                                val selected = wallet.id == selectedWalletId
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedWalletId = wallet.id },
                                    label = { Text(wallet.name, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldIncome.copy(alpha = 0.2f),
                                        selectedLabelColor = EmeraldIncome
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = MutedSilver)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = CurrencyFormatter.parseRupiahInput(amountText)
                    if (amt <= 0L) {
                        errorText = "Masukkan nominal > Rp 0"
                    } else {
                        onConfirmDeposit(amt, if (deductFromWallet && selectedWalletId != 0L) selectedWalletId else null)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldIncome,
                    contentColor = Color(0xFF0D0C10)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("goal_deposit_confirm_button")
            ) {
                Text("Setor Sekarang")
            }
        }
    )
}
