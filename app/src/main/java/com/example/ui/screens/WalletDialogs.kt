package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.R
import com.example.data.model.IconCatalog
import com.example.data.model.IndonesianBank
import com.example.data.model.IndonesianBankCatalog
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.ui.components.BankLogoBadge
import com.example.ui.components.IndonesianBankPickerSheet
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.components.WalletIconBadge
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.ui.theme.SilverInk
import com.example.ui.theme.VelvetSurface
import com.example.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageWalletsSheet(
    wallets: List<WalletEntity>,
    totalBalance: Long,
    isHidden: Boolean,
    onDismiss: () -> Unit,
    onAddWalletClick: () -> Unit,
    onEditWalletClick: (WalletEntity) -> Unit,
    onDeleteWalletClick: (WalletEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.action_manage_wallets),
                        style = MaterialTheme.typography.headlineSmall,
                        color = SilverInk
                    )
                    Text(
                        text = "Total: ${CurrencyFormatter.formatRupiah(totalBalance, hidden = isHidden)}",
                        style = MonoBodyStyle,
                        color = MoonlightSilver
                    )
                }
                Button(
                    onClick = onAddWalletClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sheet_add_wallet_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah")
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(wallets, key = { it.id }) { wallet ->
                    val accent = Color(wallet.accentHex)
                    val linkedBank = remember(wallet.iconKey) {
                        IndonesianBankCatalog.findByIconKey(wallet.iconKey)
                    }
                    VlynciaSurfaceCard(
                        containerColor = ElevatedSlate,
                        borderColor = accent.copy(alpha = 0.35f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WalletIconBadge(wallet = wallet, size = 42.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = wallet.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SilverInk
                                )
                                val typeLabel = linkedBank?.let { "Bank • Kode ${it.code}" } ?: wallet.walletType.label
                                Text(
                                    text = "$typeLabel • ${CurrencyFormatter.formatRupiah(wallet.balance, hidden = isHidden)}",
                                    style = MonoBodyStyle,
                                    color = MoonlightSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onEditWalletClick(wallet) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_wallet_${wallet.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.action_edit),
                                    tint = MoonlightSilver
                                )
                            }
                            if (wallets.size > 1) {
                                IconButton(
                                    onClick = { onDeleteWalletClick(wallet) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_wallet_${wallet.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = RoseExpense
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun WalletEditorDialog(
    initialWallet: WalletEntity?,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (id: Long, name: String, type: WalletType, balance: Long, accentHex: Long, iconKey: String) -> Unit,
    onDelete: ((WalletEntity) -> Unit)? = null
) {
    var name by remember(initialWallet) { mutableStateOf(initialWallet?.name ?: "") }
    var selectedType by remember(initialWallet) { mutableStateOf(initialWallet?.walletType ?: WalletType.BANK) }
    var selectedBank by remember(initialWallet) {
        mutableStateOf(initialWallet?.iconKey?.let { IndonesianBankCatalog.findByIconKey(it) })
    }
    var balanceText by remember(initialWallet) {
        mutableStateOf(
            if (initialWallet != null && initialWallet.balance != 0L) {
                CurrencyFormatter.formatInputGrouping(initialWallet.balance.toString())
            } else ""
        )
    }
    var selectedColorHex by remember(initialWallet) {
        mutableLongStateOf(initialWallet?.accentHex ?: IconCatalog.accentPalette.first())
    }
    var nameError by remember { mutableStateOf(false) }
    var showBankPicker by remember { mutableStateOf(false) }

    val quickPopularBanks = remember {
        IndonesianBankCatalog.allBanks.filter { it.isPopular }.take(10)
    }

    val applySelectedBank: (IndonesianBank) -> Unit = { bank ->
        val previousBankName = selectedBank?.shortName
        val shouldAutoFillName = name.isBlank() ||
            name.equals("Rekening Bank", ignoreCase = true) ||
            (previousBankName != null && name.equals(previousBankName, ignoreCase = true))
        selectedBank = bank
        if (shouldAutoFillName) {
            name = bank.shortName
            nameError = false
        }
        selectedColorHex = bank.brandHex
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetSurface,
        titleContentColor = SilverInk,
        textContentColor = MoonlightSilver,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (initialWallet == null) "Tambah Dompet Baru" else "Ubah Dompet",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Jenis Dompet Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Jenis Dompet",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSilver
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WalletType.entries.forEach { wType ->
                            val selected = selectedType == wType
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedType = wType
                                    if (wType != WalletType.BANK) {
                                        selectedBank = null
                                    }
                                },
                                label = {
                                    Text(
                                        text = when (wType) {
                                            WalletType.CASH -> "Tunai"
                                            WalletType.BANK -> "Bank"
                                            WalletType.EWALLET -> "E-Wallet"
                                        },
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonContainer,
                                    selectedLabelColor = CrimsonGlow
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) CrimsonGlow else HairlineBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wallet_type_${wType.name.lowercase()}")
                            )
                        }
                    }
                }

                // 2. Indonesian Bank Picker (when jenis = Rekening Bank)
                if (selectedType == WalletType.BANK) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pilih Bank di Indonesia",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSilver
                        )

                        Surface(
                            onClick = { showBankPicker = true },
                            shape = RoundedCornerShape(16.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(
                                width = 1.dp,
                                color = selectedBank?.let { Color(it.brandHex).copy(alpha = 0.65f) } ?: CrimsonGlow.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_bank_picker_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val currentBank = selectedBank
                                if (currentBank != null) {
                                    BankLogoBadge(bank = currentBank, size = 38.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = currentBank.shortName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SilverInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${currentBank.fullName} • ${currentBank.code}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSilver,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(CrimsonContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountBalance,
                                            contentDescription = null,
                                            tint = CrimsonGlow,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Pilih dari ${IndonesianBankCatalog.allBanks.size} Bank Indonesia",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SilverInk
                                        )
                                        Text(
                                            text = "BUMN, Swasta, Digital, Syariah, BPD & Asing",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSilver
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Buka daftar bank",
                                    tint = MoonlightSilver
                                )
                            }
                        }

                        // Quick Popular Banks Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickPopularBanks.forEach { bank ->
                                val isPicked = selectedBank?.id == bank.id
                                Surface(
                                    onClick = { applySelectedBank(bank) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isPicked) CrimsonContainer else ElevatedSlate,
                                    border = BorderStroke(
                                        width = if (isPicked) 1.25.dp else 1.dp,
                                        color = if (isPicked) CrimsonGlow else HairlineBorder
                                    ),
                                    modifier = Modifier.testTag("quick_bank_${bank.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        BankLogoBadge(bank = bank, size = 22.dp)
                                        Text(
                                            text = bank.shortName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isPicked) SilverInk else MoonlightSilver,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = { showBankPicker = true },
                                shape = RoundedCornerShape(12.dp),
                                color = CrimsonContainer.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, CrimsonGlow.copy(alpha = 0.6f)),
                                modifier = Modifier.testTag("quick_bank_all")
                            ) {
                                Text(
                                    text = "Semua (${IndonesianBankCatalog.allBanks.size})…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrimsonGlow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Wallet Name
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = {
                        Text(
                            when (selectedType) {
                                WalletType.BANK -> "Nama Rekening (mis. BCA Utama)"
                                WalletType.EWALLET -> "Nama E-Wallet (mis. GoPay, DANA)"
                                WalletType.CASH -> "Nama Dompet (mis. Dompet Tunai)"
                            }
                        )
                    },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Nama dompet wajib diisi") }
                    } else null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonGlow,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = CrimsonGlow,
                        cursorColor = CrimsonGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallet_name_input")
                )

                // 4. Balance Input
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { input ->
                        balanceText = CurrencyFormatter.formatInputGrouping(input)
                    },
                    label = { Text(if (initialWallet == null) "Saldo Awal (Rp)" else "Saldo Saat Ini (Rp)") },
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
                        .testTag("wallet_balance_input")
                )

                // 5. Accent Color
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Warna Aksen",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSilver
                    )
                    val paletteOptions = remember(selectedBank) {
                        val base = IconCatalog.accentPalette.toMutableList()
                        selectedBank?.brandHex?.let { brand ->
                            if (brand !in base) base.add(0, brand)
                        }
                        base
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        paletteOptions.forEach { hex ->
                            val color = Color(hex)
                            val isSelected = selectedColorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 0.dp,
                                        color = if (isSelected) SilverInk else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorHex = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = SilverInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            Row {
                if (initialWallet != null && canDelete && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(initialWallet) },
                        modifier = Modifier.testTag("wallet_dialog_delete_button")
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
                    if (name.trim().isEmpty()) {
                        nameError = true
                    } else {
                        val iconKey = if (selectedType == WalletType.BANK && selectedBank != null) {
                            selectedBank!!.iconKey
                        } else {
                            selectedType.defaultIconKey
                        }
                        onSave(
                            initialWallet?.id ?: 0L,
                            name.trim(),
                            selectedType,
                            CurrencyFormatter.parseRupiahInput(balanceText),
                            selectedColorHex,
                            iconKey
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("wallet_dialog_save_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    )

    if (showBankPicker) {
        IndonesianBankPickerSheet(
            selectedBankId = selectedBank?.id,
            onDismiss = { showBankPicker = false },
            onSelectBank = { bank ->
                applySelectedBank(bank)
                showBankPicker = false
            }
        )
    }
}
