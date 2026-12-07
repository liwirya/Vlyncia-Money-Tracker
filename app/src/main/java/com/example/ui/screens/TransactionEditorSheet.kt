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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CategoryCatalog
import com.example.data.model.IndonesianBank
import com.example.data.model.IndonesianBankCatalog
import com.example.data.model.IndonesianEWallet
import com.example.data.model.IndonesianEWalletCatalog
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.ui.components.BankLogoBadge
import com.example.ui.components.BrutalActionButton
import com.example.ui.components.BrutalTokens
import com.example.ui.components.EWalletLogoBadge
import com.example.ui.components.IndonesianBankPickerSheet
import com.example.ui.components.IndonesianEWalletPickerSheet
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.components.WalletIconBadge
import com.example.ui.theme.BrutalBlueFill
import com.example.ui.theme.BrutalCanvas
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MonoHeroStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    wallets: List<WalletEntity>,
    initialTransaction: TransactionEntity?,
    defaultType: TransactionType = TransactionType.EXPENSE,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        type: TransactionType,
        amount: Long,
        categoryKey: String,
        customCategoryName: String,
        walletId: Long,
        destinationWalletId: Long?,
        recipientProvider: String,
        recipientAccountNumber: String,
        recipientName: String,
        adminFee: Long,
        note: String,
        timestamp: Long
    ) -> Unit,
    onDelete: ((TransactionEntity) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember(initialTransaction, defaultType) {
        mutableStateOf(initialTransaction?.transactionType ?: defaultType)
    }
    var amountText by remember(initialTransaction) {
        mutableStateOf(
            if (initialTransaction != null && initialTransaction.amount > 0L) {
                CurrencyFormatter.formatInputGrouping(initialTransaction.amount.toString())
            } else ""
        )
    }
    var adminFeeText by remember(initialTransaction) {
        mutableStateOf(
            if (initialTransaction != null && initialTransaction.adminFee > 0L) {
                CurrencyFormatter.formatInputGrouping(initialTransaction.adminFee.toString())
            } else ""
        )
    }
    var selectedCategoryKey by remember(initialTransaction, defaultType) {
        mutableStateOf(
            initialTransaction?.categoryKey
                ?: CategoryCatalog.forType(initialTransaction?.transactionType ?: defaultType).first().key
        )
    }
    var customCategoryName by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.customCategoryName ?: "")
    }
    var selectedWalletId by remember(initialTransaction) {
        mutableLongStateOf(
            initialTransaction?.walletId ?: wallets.firstOrNull()?.id ?: 0L
        )
    }
    if (selectedWalletId == 0L || wallets.none { it.id == selectedWalletId }) {
        wallets.firstOrNull()?.id?.let { selectedWalletId = it }
    }
    var destinationWalletId by remember(initialTransaction) {
        mutableStateOf<Long?>(initialTransaction?.destinationWalletId)
    }

    // Recipient details for Bank / E-Wallet transfers
    var selectedDestBank by remember(initialTransaction) {
        mutableStateOf<IndonesianBank?>(
            initialTransaction?.recipientProvider?.takeIf { it.isNotBlank() }?.let { provider ->
                IndonesianBankCatalog.allBanks.firstOrNull {
                    it.shortName.equals(provider, ignoreCase = true) ||
                        it.fullName.equals(provider, ignoreCase = true)
                }
            }
        )
    }
    var selectedDestEWallet by remember(initialTransaction) {
        mutableStateOf<IndonesianEWallet?>(
            initialTransaction?.recipientProvider?.takeIf { it.isNotBlank() }?.let { provider ->
                IndonesianEWalletCatalog.allEWallets.firstOrNull {
                    it.name.equals(provider, ignoreCase = true)
                }
            }
        )
    }
    var recipientAccountNumber by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.recipientAccountNumber ?: "")
    }
    var recipientName by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.recipientName ?: "")
    }

    var note by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.note ?: "")
    }
    var timestampMillis by remember(initialTransaction) {
        mutableLongStateOf(initialTransaction?.timestamp ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDestBankPicker by remember { mutableStateOf(false) }
    var showDestEWalletPicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val selectedSourceWallet = wallets.firstOrNull { it.id == selectedWalletId }
    val sourceWalletType = selectedSourceWallet?.walletType ?: WalletType.CASH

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
        containerColor = BrutalCanvas,
        contentColor = BrutalInk,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                    color = BrutalInk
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

            // Neo-Brutalist 3-Way Segmented Selector
            val segShape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(segShape)
                    .background(BrutalWhite)
                    .border(BrutalTokens.BorderCard, BrutalInk, segShape)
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
                            TransactionType.EXPENSE -> CrimsonPrimary
                            TransactionType.INCOME -> BrutalMintFill
                            TransactionType.TRANSFER -> BrutalYellow
                        }
                        val activeText = when (type) {
                            TransactionType.EXPENSE -> BrutalWhite
                            else -> BrutalInk
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isSelected) activeBg else Color.Transparent)
                                .border(
                                    width = if (isSelected) BrutalTokens.BorderControl else 0.dp,
                                    color = if (isSelected) BrutalInk else Color.Transparent,
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .clickable {
                                    selectedType = type
                                    validationError = null
                                    if (type != TransactionType.TRANSFER) {
                                        val validCategories = CategoryCatalog.forType(type)
                                        if (validCategories.none { it.key == selectedCategoryKey }) {
                                            selectedCategoryKey = validCategories.first().key
                                        }
                                    }
                                }
                                .minimumInteractiveComponentSize()
                                .testTag("tx_type_${type.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) activeText else MutedSilver,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 1. Amount Input + Quick Chips (Always FIRST — including for Bank & E-Wallet Transfer)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        amountText = CurrencyFormatter.formatInputGrouping(raw)
                        validationError = null
                    },
                    label = {
                        Text(
                            if (selectedType == TransactionType.TRANSFER) {
                                "Nominal Transfer (Rp)"
                            } else {
                                stringResource(R.string.label_amount_idr)
                            }
                        )
                    },
                    prefix = {
                        Text(
                            text = "Rp ",
                            style = MonoHeroStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                            color = BrutalInk
                        )
                    },
                    textStyle = MonoHeroStyle.copy(fontSize = 24.sp, color = BrutalInk),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BrutalWhite,
                        unfocusedContainerColor = BrutalWhite,
                        focusedBorderColor = BrutalInk,
                        unfocusedBorderColor = BrutalInk,
                        focusedLabelColor = BrutalInk,
                        cursorColor = CrimsonPrimary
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
                            shape = RoundedCornerShape(9.dp),
                            color = BrutalWhite,
                            border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                            modifier = Modifier.testTag("quick_amount_$delta")
                        ) {
                            Text(
                                text = label,
                                style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // 2. Source Wallet Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (selectedType == TransactionType.TRANSFER) {
                        stringResource(R.string.label_source_wallet)
                    } else {
                        stringResource(R.string.label_select_wallet)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = BrutalInk
                )
                WalletChipRow(
                    wallets = wallets,
                    selectedId = selectedWalletId,
                    onSelect = { id ->
                        val prevType = wallets.firstOrNull { it.id == selectedWalletId }?.walletType
                        val nextType = wallets.firstOrNull { it.id == id }?.walletType
                        selectedWalletId = id
                        if (destinationWalletId == id) {
                            destinationWalletId = null
                        }
                        if (prevType != nextType) {
                            selectedDestBank = null
                            selectedDestEWallet = null
                            destinationWalletId = null
                        }
                        validationError = null
                    },
                    tagPrefix = "source_wallet"
                )
            }

            // 3. Transfer Destination Flow (Tailored to Bank, E-Wallet, or Cash source wallet)
            if (selectedType == TransactionType.TRANSFER) {
                when (sourceWalletType) {
                    WalletType.BANK -> {
                        TransferBankDestinationSection(
                            otherOwnBankWallets = wallets.filter {
                                it.id != selectedWalletId && it.walletType == WalletType.BANK
                            },
                            linkedOwnWalletId = destinationWalletId,
                            selectedBank = selectedDestBank,
                            accountNumber = recipientAccountNumber,
                            recipientName = recipientName,
                            onSelectOwnWallet = { ownWallet ->
                                if (ownWallet == null) {
                                    destinationWalletId = null
                                } else {
                                    destinationWalletId = ownWallet.id
                                    selectedDestBank = IndonesianBankCatalog.findByIconKey(ownWallet.iconKey)
                                    if (ownWallet.accountNumber.isNotBlank()) {
                                        recipientAccountNumber = ownWallet.accountNumber
                                    }
                                    recipientName = ownWallet.name
                                    validationError = null
                                }
                            },
                            onOpenBankPicker = { showDestBankPicker = true },
                            onAccountNumberChange = { raw ->
                                recipientAccountNumber = raw.filter { it.isDigit() }.take(24)
                                validationError = null
                            },
                            onRecipientNameChange = {
                                recipientName = it
                                validationError = null
                            }
                        )
                    }

                    WalletType.EWALLET -> {
                        TransferEWalletDestinationSection(
                            otherOwnEWallets = wallets.filter {
                                it.id != selectedWalletId && it.walletType == WalletType.EWALLET
                            },
                            linkedOwnWalletId = destinationWalletId,
                            selectedEWallet = selectedDestEWallet,
                            accountNumber = recipientAccountNumber,
                            recipientName = recipientName,
                            onSelectOwnWallet = { ownWallet ->
                                if (ownWallet == null) {
                                    destinationWalletId = null
                                } else {
                                    destinationWalletId = ownWallet.id
                                    selectedDestEWallet = IndonesianEWalletCatalog.findByIconKey(ownWallet.iconKey)
                                    if (ownWallet.accountNumber.isNotBlank()) {
                                        recipientAccountNumber = ownWallet.accountNumber
                                    }
                                    recipientName = ownWallet.name
                                    validationError = null
                                }
                            },
                            onOpenEWalletPicker = { showDestEWalletPicker = true },
                            onAccountNumberChange = { raw ->
                                recipientAccountNumber = raw.filter { it.isDigit() }.take(20)
                                validationError = null
                            },
                            onRecipientNameChange = {
                                recipientName = it
                                validationError = null
                            }
                        )
                    }

                    WalletType.CASH -> {
                        val availableTargets = wallets.filter { it.id != selectedWalletId }
                        val resolvedDestId = destinationWalletId ?: availableTargets.firstOrNull()?.id ?: 0L
                        if (destinationWalletId == null && resolvedDestId != 0L) {
                            destinationWalletId = resolvedDestId
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.label_destination_wallet),
                                style = MaterialTheme.typography.labelLarge,
                                color = BrutalInk
                            )
                            WalletChipRow(
                                wallets = availableTargets,
                                selectedId = destinationWalletId ?: 0L,
                                onSelect = { id ->
                                    destinationWalletId = id
                                    validationError = null
                                },
                                tagPrefix = "dest_wallet"
                            )
                        }
                    }
                }

                // Optional Transfer Admin Fee (counts as Expense & reduces source wallet balance)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = adminFeeText,
                        onValueChange = { raw ->
                            adminFeeText = CurrencyFormatter.formatInputGrouping(raw)
                        },
                        label = { Text("Biaya Admin Transfer (opsional)") },
                        placeholder = { Text("0 (Gratis)", color = MutedSilver) },
                        prefix = {
                            Text(
                                text = "Rp ",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk
                            )
                        },
                        supportingText = {
                            Text(
                                text = "Nominal transfer antar dompet tidak merusak Saldo Bersih; hanya biaya admin yang tercatat sebagai pengeluaran.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = BrutalWhite,
                            unfocusedContainerColor = BrutalWhite,
                            focusedBorderColor = BrutalInk,
                            unfocusedBorderColor = BrutalInk,
                            focusedLabelColor = BrutalInk,
                            cursorColor = CrimsonPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tx_transfer_admin_fee_input")
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf(0L to "Gratis", 2_500L to "BI-FAST 2,5rb", 6_500L to "Antar Bank 6,5rb").forEach { (feeVal, feeLabel) ->
                            Surface(
                                onClick = {
                                    adminFeeText = if (feeVal == 0L) "" else CurrencyFormatter.formatInputGrouping(feeVal.toString())
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = BrutalWhite,
                                border = BorderStroke(BrutalTokens.BorderControl, BrutalInk)
                            ) {
                                Text(
                                    text = feeLabel,
                                    style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                    color = BrutalInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Category Selection (for Expense / Income)
            if (selectedType != TransactionType.TRANSFER) {
                val categories = CategoryCatalog.forType(selectedType)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.label_select_category),
                        style = MaterialTheme.typography.labelLarge,
                        color = BrutalInk
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.forEach { cat ->
                            val isSelected = selectedCategoryKey == cat.key
                            Surface(
                                onClick = {
                                    selectedCategoryKey = cat.key
                                    validationError = null
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) BrutalYellow else BrutalWhite,
                                border = BorderStroke(
                                    width = if (isSelected) BrutalTokens.BorderCard else BrutalTokens.BorderControl,
                                    color = BrutalInk
                                ),
                                modifier = Modifier.testTag("cat_chip_${cat.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = cat.label,
                                        tint = BrutalInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BrutalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Dynamic required input when "Lainnya" is chosen on Expense or Income tab
                    if (CategoryCatalog.isOtherCategory(selectedCategoryKey)) {
                        OutlinedTextField(
                            value = customCategoryName,
                            onValueChange = {
                                customCategoryName = it
                                validationError = null
                            },
                            label = { Text("${stringResource(R.string.label_custom_category)} *") },
                            placeholder = {
                                Text(
                                    text = if (selectedType == TransactionType.INCOME) {
                                        stringResource(R.string.hint_custom_category_income)
                                    } else {
                                        stringResource(R.string.hint_custom_category_expense)
                                    },
                                    color = MutedSilver
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = BrutalWhite,
                                unfocusedContainerColor = BrutalWhite,
                                focusedBorderColor = BrutalInk,
                                unfocusedBorderColor = BrutalInk,
                                focusedLabelColor = BrutalInk,
                                cursorColor = CrimsonPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tx_custom_category_input")
                        )
                    }
                }
            }

            // 5. Date & Note
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    color = BrutalWhite,
                    border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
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
                                tint = BrutalInk,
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
                            color = BrutalInk,
                            modifier = Modifier.testTag("tx_selected_date_label")
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.label_note_optional)) },
                    placeholder = { Text(stringResource(R.string.hint_note), color = MutedSilver) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BrutalWhite,
                        unfocusedContainerColor = BrutalWhite,
                        focusedBorderColor = BrutalInk,
                        unfocusedBorderColor = BrutalInk,
                        focusedLabelColor = BrutalInk,
                        cursorColor = CrimsonPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_note_input")
                )
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = RoseExpense
                )
            }

            // 6. Save Button
            BrutalActionButton(
                text = if (initialTransaction == null) "Simpan ${selectedType.label}" else "Simpan Perubahan",
                onClick = {
                    val amount = CurrencyFormatter.parseRupiahInput(amountText)
                    val parsedTransferAdminFee = if (selectedType == TransactionType.TRANSFER) {
                        CurrencyFormatter.parseRupiahInput(adminFeeText)
                    } else 0L
                    val cleanAccountNum = recipientAccountNumber.filter { it.isDigit() }
                    val cleanRecipientName = recipientName.trim()

                    when {
                        amount <= 0L -> {
                            validationError = "Masukkan nominal lebih dari Rp 0"
                        }
                        selectedWalletId == 0L -> {
                            validationError = "Pilih dompet terlebih dahulu"
                        }
                        selectedType == TransactionType.TRANSFER && sourceWalletType == WalletType.BANK -> {
                            when {
                                selectedDestBank == null ->
                                    validationError = "Pilih bank tujuan terlebih dahulu"
                                cleanAccountNum.length < 5 ->
                                    validationError = "Nomor rekening tujuan wajib diisi (hanya angka, min. 5 digit)"
                                cleanRecipientName.isEmpty() ->
                                    validationError = "Nama penerima / pemilik rekening tujuan wajib diisi"
                                else -> onSave(
                                    initialTransaction?.id ?: 0L,
                                    selectedType,
                                    amount,
                                    "transfer",
                                    "",
                                    selectedWalletId,
                                    destinationWalletId?.takeIf { it != selectedWalletId },
                                    selectedDestBank!!.shortName,
                                    cleanAccountNum,
                                    cleanRecipientName,
                                    parsedTransferAdminFee,
                                    note,
                                    timestampMillis
                                )
                            }
                        }
                        selectedType == TransactionType.TRANSFER && sourceWalletType == WalletType.EWALLET -> {
                            when {
                                selectedDestEWallet == null ->
                                    validationError = "Pilih e-wallet tujuan terlebih dahulu"
                                cleanAccountNum.length < 8 ->
                                    validationError = "Nomor HP / akun e-wallet tujuan wajib diisi (hanya angka, min. 8 digit)"
                                cleanRecipientName.isEmpty() ->
                                    validationError = "Nama penerima / akun tujuan wajib diisi"
                                else -> onSave(
                                    initialTransaction?.id ?: 0L,
                                    selectedType,
                                    amount,
                                    "transfer",
                                    "",
                                    selectedWalletId,
                                    destinationWalletId?.takeIf { it != selectedWalletId },
                                    selectedDestEWallet!!.name,
                                    cleanAccountNum,
                                    cleanRecipientName,
                                    parsedTransferAdminFee,
                                    note,
                                    timestampMillis
                                )
                            }
                        }
                        selectedType == TransactionType.TRANSFER -> {
                            val destId = destinationWalletId
                            when {
                                wallets.size < 2 ->
                                    validationError = "Tambahkan minimal 2 dompet untuk melakukan transfer"
                                destId == null || destId == selectedWalletId ->
                                    validationError = "Pilih dompet tujuan yang berbeda dari dompet asal"
                                else -> onSave(
                                    initialTransaction?.id ?: 0L,
                                    selectedType,
                                    amount,
                                    "transfer",
                                    "",
                                    selectedWalletId,
                                    destId,
                                    "",
                                    "",
                                    "",
                                    parsedTransferAdminFee,
                                    note,
                                    timestampMillis
                                )
                            }
                        }
                        CategoryCatalog.isOtherCategory(selectedCategoryKey) && customCategoryName.trim().isEmpty() -> {
                            validationError = "Keterangan / Nama Kategori Lainnya wajib diisi"
                        }
                        else -> {
                            val resolvedCustomCat = if (CategoryCatalog.isOtherCategory(selectedCategoryKey)) {
                                customCategoryName.trim()
                            } else ""
                            onSave(
                                initialTransaction?.id ?: 0L,
                                selectedType,
                                amount,
                                selectedCategoryKey,
                                resolvedCustomCat,
                                selectedWalletId,
                                null,
                                "",
                                "",
                                "",
                                0L,
                                note,
                                timestampMillis
                            )
                        }
                    }
                },
                containerColor = when (selectedType) {
                    TransactionType.EXPENSE -> CrimsonPrimary
                    TransactionType.INCOME -> BrutalMintFill
                    TransactionType.TRANSFER -> BrutalYellow
                },
                contentColor = if (selectedType == TransactionType.EXPENSE) BrutalWhite else BrutalInk,
                height = 54.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_save_button")
            )
            Spacer(Modifier.height(8.dp))
        }
    }

    // Timezone-safe DatePicker (fixes off-by-one UTC shift & allows today/future dates freely)
    if (showDatePicker) {
        val initialUtcMillis = remember(timestampMillis) {
            DateTimeHelper.localMillisToUtcDatePickerMillis(timestampMillis)
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis,
            selectableDates = DatePickerDefaults.AllDates
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { pickedUtcMillis ->
                            timestampMillis = DateTimeHelper.utcDatePickerMillisToLocalMillis(
                                utcPickerMillis = pickedUtcMillis,
                                referenceLocalMillis = timestampMillis
                            )
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("tx_date_confirm_button")
                ) {
                    Text("Pilih", color = CrimsonPrimary, fontWeight = FontWeight.Bold)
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

    if (showDestBankPicker) {
        IndonesianBankPickerSheet(
            selectedBankId = selectedDestBank?.id,
            title = "Pilih Bank Tujuan",
            onDismiss = { showDestBankPicker = false },
            onSelectBank = { bank ->
                selectedDestBank = bank
                validationError = null
                showDestBankPicker = false
            }
        )
    }

    if (showDestEWalletPicker) {
        IndonesianEWalletPickerSheet(
            selectedEWalletId = selectedDestEWallet?.id,
            title = "Pilih E-Wallet Tujuan",
            onDismiss = { showDestEWalletPicker = false },
            onSelectEWallet = { ew ->
                selectedDestEWallet = ew
                validationError = null
                showDestEWalletPicker = false
            }
        )
    }
}

@Composable
private fun TransferBankDestinationSection(
    otherOwnBankWallets: List<WalletEntity>,
    linkedOwnWalletId: Long?,
    selectedBank: IndonesianBank?,
    accountNumber: String,
    recipientName: String,
    onSelectOwnWallet: (WalletEntity?) -> Unit,
    onOpenBankPicker: () -> Unit,
    onAccountNumberChange: (String) -> Unit,
    onRecipientNameChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Tujuan Transfer Bank",
            style = MaterialTheme.typography.labelLarge,
            color = BrutalInk
        )

        if (otherOwnBankWallets.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = linkedOwnWalletId == null,
                    onClick = { onSelectOwnWallet(null) },
                    label = {
                        Text(
                            "Rekening Lain",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = BrutalWhite,
                        labelColor = BrutalInk,
                        selectedContainerColor = BrutalYellow,
                        selectedLabelColor = BrutalInk
                    ),
                    border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                    shape = RoundedCornerShape(9.dp)
                )
                otherOwnBankWallets.forEach { w ->
                    val selected = linkedOwnWalletId == w.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectOwnWallet(w) },
                        leadingIcon = { WalletIconBadge(wallet = w, size = 18.dp) },
                        label = {
                            Text(
                                "Ke ${w.name}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = BrutalWhite,
                            labelColor = BrutalInk,
                            selectedContainerColor = BrutalMintFill,
                            selectedLabelColor = BrutalInk
                        ),
                        border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                        shape = RoundedCornerShape(9.dp)
                    )
                }
            }
        }

        // Bank Tujuan Selector
        VlynciaSurfaceCard(
            onClick = onOpenBankPicker,
            containerColor = BrutalWhite,
            shadowOffset = BrutalTokens.ShadowControl,
            cornerRadius = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("transfer_dest_bank_picker")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedBank != null) {
                    BankLogoBadge(bank = selectedBank, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedBank.shortName,
                            style = MaterialTheme.typography.titleSmall,
                            color = BrutalInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedBank.fullName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(BrutalYellow)
                            .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = BrutalInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pilih Bank Tujuan",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrutalInk
                        )
                        Text(
                            text = "Cari dari seluruh bank di Indonesia",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = BrutalInk
                )
            }
        }

        // Nomor Rekening Tujuan (Numeric Only)
        OutlinedTextField(
            value = accountNumber,
            onValueChange = onAccountNumberChange,
            label = { Text("Nomor Rekening Tujuan") },
            placeholder = { Text("Masukkan nomor rekening (hanya angka)", color = MutedSilver) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BrutalWhite,
                unfocusedContainerColor = BrutalWhite,
                focusedBorderColor = BrutalInk,
                unfocusedBorderColor = BrutalInk,
                focusedLabelColor = BrutalInk,
                cursorColor = CrimsonPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("transfer_dest_account_input")
        )

        // Nama Penerima / Pemilik Rekening Tujuan
        OutlinedTextField(
            value = recipientName,
            onValueChange = onRecipientNameChange,
            label = { Text("Nama Penerima / Pemilik Rekening Tujuan") },
            placeholder = { Text("Mis. Budi Santoso", color = MutedSilver) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BrutalWhite,
                unfocusedContainerColor = BrutalWhite,
                focusedBorderColor = BrutalInk,
                unfocusedBorderColor = BrutalInk,
                focusedLabelColor = BrutalInk,
                cursorColor = CrimsonPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("transfer_recipient_name_input")
        )
    }
}

@Composable
private fun TransferEWalletDestinationSection(
    otherOwnEWallets: List<WalletEntity>,
    linkedOwnWalletId: Long?,
    selectedEWallet: IndonesianEWallet?,
    accountNumber: String,
    recipientName: String,
    onSelectOwnWallet: (WalletEntity?) -> Unit,
    onOpenEWalletPicker: () -> Unit,
    onAccountNumberChange: (String) -> Unit,
    onRecipientNameChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Tujuan Transfer E-Wallet",
            style = MaterialTheme.typography.labelLarge,
            color = BrutalInk
        )

        if (otherOwnEWallets.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = linkedOwnWalletId == null,
                    onClick = { onSelectOwnWallet(null) },
                    label = {
                        Text(
                            "Akun Lain",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = BrutalWhite,
                        labelColor = BrutalInk,
                        selectedContainerColor = BrutalYellow,
                        selectedLabelColor = BrutalInk
                    ),
                    border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                    shape = RoundedCornerShape(9.dp)
                )
                otherOwnEWallets.forEach { w ->
                    val selected = linkedOwnWalletId == w.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectOwnWallet(w) },
                        leadingIcon = { WalletIconBadge(wallet = w, size = 18.dp) },
                        label = {
                            Text(
                                "Ke ${w.name}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = BrutalWhite,
                            labelColor = BrutalInk,
                            selectedContainerColor = BrutalMintFill,
                            selectedLabelColor = BrutalInk
                        ),
                        border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                        shape = RoundedCornerShape(9.dp)
                    )
                }
            }
        }

        // E-Wallet Tujuan Selector
        VlynciaSurfaceCard(
            onClick = onOpenEWalletPicker,
            containerColor = BrutalWhite,
            shadowOffset = BrutalTokens.ShadowControl,
            cornerRadius = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("transfer_dest_ewallet_picker")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedEWallet != null) {
                    EWalletLogoBadge(eWallet = selectedEWallet, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedEWallet.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = BrutalInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedEWallet.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(BrutalMintFill)
                            .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = BrutalInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pilih E-Wallet Tujuan",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrutalInk
                        )
                        Text(
                            text = "GoPay, OVO, DANA, ShopeePay, LinkAja, dll.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = BrutalInk
                )
            }
        }

        // Nomor HP / Nomor Akun E-Wallet Tujuan (Numeric Only)
        OutlinedTextField(
            value = accountNumber,
            onValueChange = onAccountNumberChange,
            label = { Text("Nomor HP / Nomor Akun E-Wallet Tujuan") },
            placeholder = { Text("Mis. 081234567890", color = MutedSilver) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BrutalWhite,
                unfocusedContainerColor = BrutalWhite,
                focusedBorderColor = BrutalInk,
                unfocusedBorderColor = BrutalInk,
                focusedLabelColor = BrutalInk,
                cursorColor = CrimsonPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("transfer_dest_phone_input")
        )

        // Nama Penerima / Akun Tujuan
        OutlinedTextField(
            value = recipientName,
            onValueChange = onRecipientNameChange,
            label = { Text("Nama Penerima / Akun Tujuan") },
            placeholder = { Text("Mis. Siti Rahma", color = MutedSilver) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BrutalWhite,
                unfocusedContainerColor = BrutalWhite,
                focusedBorderColor = BrutalInk,
                unfocusedBorderColor = BrutalInk,
                focusedLabelColor = BrutalInk,
                cursorColor = CrimsonPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("transfer_recipient_name_input")
        )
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
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = BrutalWhite,
                    labelColor = BrutalInk,
                    selectedContainerColor = BrutalBlueFill.copy(alpha = 0.4f),
                    selectedLabelColor = BrutalInk
                ),
                border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("${tagPrefix}_${wallet.id}")
            )
        }
    }
}
