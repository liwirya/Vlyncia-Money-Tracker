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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CategoryCatalog
import com.example.data.model.IconCatalog
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.ui.components.WalletIconBadge
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoHeroStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.ui.theme.SilverInk
import com.example.ui.theme.VelvetSurface
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    wallets: List<WalletEntity>,
    initialTransaction: TransactionEntity?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        type: TransactionType,
        amount: Long,
        categoryKey: String,
        walletId: Long,
        destinationWalletId: Long?,
        note: String,
        timestamp: Long
    ) -> Unit,
    onDelete: ((TransactionEntity) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.transactionType ?: TransactionType.EXPENSE)
    }
    var amountText by remember(initialTransaction) {
        mutableStateOf(
            if (initialTransaction != null && initialTransaction.amount > 0L) {
                CurrencyFormatter.formatInputGrouping(initialTransaction.amount.toString())
            } else ""
        )
    }
    var selectedCategoryKey by remember(initialTransaction) {
        mutableStateOf(
            initialTransaction?.categoryKey
                ?: CategoryCatalog.expenseCategories.first().key
        )
    }
    var selectedWalletId by remember(initialTransaction, wallets) {
        mutableLongStateOf(
            initialTransaction?.walletId ?: wallets.firstOrNull()?.id ?: 0L
        )
    }
    var destinationWalletId by remember(initialTransaction, wallets) {
        mutableLongStateOf(
            initialTransaction?.destinationWalletId
                ?: wallets.firstOrNull { it.id != selectedWalletId }?.id
                ?: wallets.firstOrNull()?.id
                ?: 0L
        )
    }
    var note by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.note ?: "")
    }
    var timestampMillis by remember(initialTransaction) {
        mutableLongStateOf(initialTransaction?.timestamp ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val quickAmounts = remember {
        listOf(
            10_000L to "+10rb",
            25_000L to "+25rb",
            50_000L to "+50rb",
            100_000L to "+100rb",
            500_000L to "+500rb"
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VelvetSurface,
        contentColor = SilverInk,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialTransaction == null) {
                        stringResource(R.string.title_new_transaction)
                    } else {
                        stringResource(R.string.title_edit_transaction)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = SilverInk
                )
                if (initialTransaction != null && onDelete != null) {
                    IconButton(
                        onClick = { onDelete(initialTransaction) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_transaction_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = RoseExpense
                        )
                    }
                }
            }

            // 3-Way Segmented Transaction Type Selector
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TransactionType.entries.forEach { type ->
                        val isSelected = selectedType == type
                        val activeBg = when (type) {
                            TransactionType.EXPENSE -> CrimsonContainer
                            TransactionType.INCOME -> EmeraldContainer
                            TransactionType.TRANSFER -> AmberContainer
                        }
                        val activeText = when (type) {
                            TransactionType.EXPENSE -> CrimsonGlow
                            TransactionType.INCOME -> EmeraldIncome
                            TransactionType.TRANSFER -> AmberWarning
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) activeBg else Color.Transparent)
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = if (isSelected) activeText.copy(alpha = 0.6f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedType = type
                                    validationError = null
                                    if (type != TransactionType.TRANSFER) {
                                        val validCategories = CategoryCatalog.forType(type)
                                        if (validCategories.none { it.key == selectedCategoryKey }) {
                                            selectedCategoryKey = validCategories.first().key
                                        }
                                    } else if (destinationWalletId == selectedWalletId) {
                                        destinationWalletId = wallets.firstOrNull { it.id != selectedWalletId }?.id
                                            ?: selectedWalletId
                                    }
                                }
                                .minimumInteractiveComponentSize()
                                .testTag("tx_type_${type.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) activeText else MutedSilver
                            )
                        }
                    }
                }
            }

            // Amount Input + Quick Chips
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        amountText = CurrencyFormatter.formatInputGrouping(raw)
                        validationError = null
                    },
                    label = { Text(stringResource(R.string.label_amount_idr)) },
                    prefix = {
                        Text(
                            text = "Rp ",
                            style = MonoHeroStyle.copy(fontSize = 22.sp),
                            color = MoonlightSilver
                        )
                    },
                    textStyle = MonoHeroStyle.copy(fontSize = 24.sp, color = SilverInk),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedSlate,
                        unfocusedContainerColor = ElevatedSlate,
                        focusedBorderColor = CrimsonGlow,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = CrimsonGlow,
                        cursorColor = CrimsonGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_amount_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickAmounts.forEach { (delta, label) ->
                        Surface(
                            onClick = {
                                val current = CurrencyFormatter.parseRupiahInput(amountText)
                                amountText = CurrencyFormatter.formatInputGrouping((current + delta).toString())
                                validationError = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.testTag("quick_amount_$delta")
                        ) {
                            Text(
                                text = label,
                                style = MonoSmallStyle,
                                color = MoonlightSilver,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Wallet Selection (Source + Destination for Transfer)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (selectedType == TransactionType.TRANSFER) {
                        stringResource(R.string.label_source_wallet)
                    } else {
                        stringResource(R.string.label_select_wallet)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MoonlightSilver
                )
                WalletChipRow(
                    wallets = wallets,
                    selectedId = selectedWalletId,
                    onSelect = { id ->
                        selectedWalletId = id
                        validationError = null
                    },
                    tagPrefix = "source_wallet"
                )

                if (selectedType == TransactionType.TRANSFER) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.label_destination_wallet),
                        style = MaterialTheme.typography.labelLarge,
                        color = MoonlightSilver
                    )
                    WalletChipRow(
                        wallets = wallets,
                        selectedId = destinationWalletId,
                        onSelect = { id ->
                            destinationWalletId = id
                            validationError = null
                        },
                        tagPrefix = "dest_wallet"
                    )
                }
            }

            // Category Selection (Expense & Income)
            if (selectedType != TransactionType.TRANSFER) {
                val categories = CategoryCatalog.forType(selectedType)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.label_select_category),
                        style = MaterialTheme.typography.labelLarge,
                        color = MoonlightSilver
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.forEach { cat ->
                            val isSelected = selectedCategoryKey == cat.key
                            Surface(
                                onClick = { selectedCategoryKey = cat.key },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) cat.color.copy(alpha = 0.22f) else ElevatedSlate,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) cat.color else HairlineBorder
                                ),
                                modifier = Modifier.testTag("cat_chip_${cat.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = cat.label,
                                        tint = if (isSelected) cat.color else MutedSilver,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) SilverInk else MoonlightSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Date & Note Row
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    color = ElevatedSlate,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_date_picker_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = stringResource(R.string.label_date),
                                tint = CrimsonGlow,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_date),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver
                            )
                        }
                        Text(
                            text = DateTimeHelper.formatFullDate(timestampMillis),
                            style = MaterialTheme.typography.titleSmall,
                            color = SilverInk
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.label_note_optional)) },
                    placeholder = { Text(stringResource(R.string.hint_note), color = MutedSilver) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedSlate,
                        unfocusedContainerColor = ElevatedSlate,
                        focusedBorderColor = CrimsonGlow,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = CrimsonGlow,
                        cursorColor = CrimsonGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_note_input")
                )
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = RoseExpense
                )
            }

            // Save Button
            Button(
                onClick = {
                    val amount = CurrencyFormatter.parseRupiahInput(amountText)
                    when {
                        amount <= 0L -> validationError = "Masukkan nominal lebih dari Rp 0"
                        selectedWalletId == 0L -> validationError = "Pilih dompet terlebih dahulu"
                        selectedType == TransactionType.TRANSFER && wallets.size < 2 ->
                            validationError = "Tambahkan minimal 2 dompet untuk melakukan transfer"
                        selectedType == TransactionType.TRANSFER && selectedWalletId == destinationWalletId ->
                            validationError = "Dompet asal dan tujuan tidak boleh sama"
                        else -> {
                            onSave(
                                initialTransaction?.id ?: 0L,
                                selectedType,
                                amount,
                                selectedCategoryKey,
                                selectedWalletId,
                                if (selectedType == TransactionType.TRANSFER) destinationWalletId else null,
                                note,
                                timestampMillis
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (selectedType) {
                        TransactionType.EXPENSE -> CrimsonPrimary
                        TransactionType.INCOME -> EmeraldIncome
                        TransactionType.TRANSFER -> AmberWarning
                    },
                    contentColor = if (selectedType == TransactionType.EXPENSE) SilverInk else Color(0xFF0D0C10)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("tx_save_button")
            ) {
                Text(
                    text = if (initialTransaction == null) "Simpan ${selectedType.label}" else "Simpan Perubahan",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = timestampMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { picked ->
                            timestampMillis = picked
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = CrimsonGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel), color = MutedSilver)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun WalletChipRow(
    wallets: List<WalletEntity>,
    selectedId: Long,
    onSelect: (Long) -> Unit,
    tagPrefix: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        wallets.forEach { wallet ->
            val selected = wallet.id == selectedId
            val accent = Color(wallet.accentHex)
            FilterChip(
                selected = selected,
                onClick = { onSelect(wallet.id) },
                leadingIcon = {
                    WalletIconBadge(
                        wallet = wallet,
                        size = 20.dp
                    )
                },
                label = {
                    Text(
                        text = wallet.name,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = ElevatedSlate,
                    labelColor = MoonlightSilver,
                    selectedContainerColor = accent.copy(alpha = 0.2f),
                    selectedLabelColor = SilverInk
                ),
                border = BorderStroke(1.dp, if (selected) accent else HairlineBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("${tagPrefix}_${wallet.id}")
            )
        }
    }
}
