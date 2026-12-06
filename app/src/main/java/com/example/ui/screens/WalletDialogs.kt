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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.IconCatalog
import com.example.data.model.IndonesianBank
import com.example.data.model.IndonesianBankCatalog
import com.example.data.model.IndonesianEWallet
import com.example.data.model.IndonesianEWalletCatalog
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
import com.example.ui.theme.BrutalCanvas
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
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
        containerColor = BrutalCanvas,
        contentColor = BrutalInk,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_manage_wallets),
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrutalInk,
                        maxLines = 1
                    )
                    Text(
                        text = "Total ${CurrencyFormatter.formatRupiah(totalBalance, hidden = isHidden)}",
                        style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold),
                        color = MutedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                BrutalActionButton(
                    text = "Tambah",
                    onClick = onAddWalletClick,
                    containerColor = CrimsonPrimary,
                    contentColor = BrutalWhite,
                    icon = Icons.Rounded.Add,
                    height = 44.dp,
                    modifier = Modifier.testTag("sheet_add_wallet_button")
                )
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(wallets, key = { it.id }) { wallet ->
                    val linkedBank = remember(wallet.iconKey) {
                        IndonesianBankCatalog.findByIconKey(wallet.iconKey)
                    }
                    val linkedEWallet = remember(wallet.iconKey) {
                        IndonesianEWalletCatalog.findByIconKey(wallet.iconKey)
                    }
                    VlynciaSurfaceCard(
                        containerColor = BrutalWhite,
                        shadowOffset = BrutalTokens.ShadowMedium
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WalletIconBadge(wallet = wallet, size = 42.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = wallet.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrutalInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val typeLabel = linkedBank?.shortName
                                    ?: linkedEWallet?.name
                                    ?: wallet.walletType.label
                                Text(
                                    text = "$typeLabel • ${CurrencyFormatter.formatRupiah(wallet.balance, hidden = isHidden)}",
                                    style = MonoBodyStyle,
                                    color = MutedSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (wallet.accountNumber.isNotBlank()) {
                                    Text(
                                        text = if (wallet.walletType == WalletType.EWALLET) {
                                            "Akun: ${wallet.accountNumber}"
                                        } else {
                                            "No. Rek: ${wallet.accountNumber}"
                                        },
                                        style = MonoSmallStyle,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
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
                                    tint = BrutalInk,
                                    modifier = Modifier.size(20.dp)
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
                                        tint = RoseExpense,
                                        modifier = Modifier.size(20.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletEditorSheet(
    initialWallet: WalletEntity?,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        name: String,
        type: WalletType,
        balance: Long,
        accentHex: Long,
        iconKey: String,
        accountNumber: String
    ) -> Unit,
    onDelete: ((WalletEntity) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(initialWallet) { mutableStateOf(initialWallet?.name ?: "") }
    var selectedType by remember(initialWallet) { mutableStateOf(initialWallet?.walletType ?: WalletType.BANK) }
    var selectedBank by remember(initialWallet) {
        mutableStateOf(initialWallet?.iconKey?.let { IndonesianBankCatalog.findByIconKey(it) })
    }
    var selectedEWallet by remember(initialWallet) {
        mutableStateOf(initialWallet?.iconKey?.let { IndonesianEWalletCatalog.findByIconKey(it) })
    }
    var accountNumber by remember(initialWallet) {
        mutableStateOf(initialWallet?.accountNumber ?: "")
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
    var showEWalletPicker by remember { mutableStateOf(false) }

    val quickPopularBanks = remember {
        IndonesianBankCatalog.allBanks.filter { it.isPopular }.take(10)
    }
    val quickPopularEWallets = remember {
        IndonesianEWalletCatalog.allEWallets.filter { it.isPopular }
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

    val applySelectedEWallet: (IndonesianEWallet) -> Unit = { ew ->
        val previousEWalletName = selectedEWallet?.name
        val shouldAutoFillName = !ew.isOther && (
            name.isBlank() ||
                name.equals("E-Wallet", ignoreCase = true) ||
                (previousEWalletName != null && name.equals(previousEWalletName, ignoreCase = true))
            )
        selectedEWallet = ew
        if (shouldAutoFillName) {
            name = ew.name
            nameError = false
        }
        selectedColorHex = ew.brandHex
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
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialWallet == null) "Tambah Dompet Baru" else "Ubah Dompet",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BrutalInk
                )
                if (initialWallet != null && canDelete && onDelete != null) {
                    IconButton(
                        onClick = { onDelete(initialWallet) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wallet_dialog_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = RoseExpense
                        )
                    }
                }
            }

            // 1. Neo-Brutalist 3-Way Segmented Wallet Type Bar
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
                    WalletType.entries.forEach { wType ->
                        val selected = selectedType == wType
                        val label = when (wType) {
                            WalletType.CASH -> "Tunai"
                            WalletType.BANK -> "Bank"
                            WalletType.EWALLET -> "E-Wallet"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) BrutalYellow else Color.Transparent)
                                .border(
                                    width = if (selected) BrutalTokens.BorderControl else 0.dp,
                                    color = if (selected) BrutalInk else Color.Transparent,
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .clickable {
                                    selectedType = wType
                                    if (wType != WalletType.BANK) selectedBank = null
                                    if (wType != WalletType.EWALLET) selectedEWallet = null
                                    if (wType == WalletType.CASH) accountNumber = ""
                                }
                                .minimumInteractiveComponentSize()
                                .testTag("wallet_type_${wType.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) BrutalInk else MutedSilver,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 2A. Indonesian Bank Picker (Clean — No Bank Codes!)
            if (selectedType == WalletType.BANK) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih Bank di Indonesia",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrutalInk
                    )

                    VlynciaSurfaceCard(
                        onClick = { showBankPicker = true },
                        containerColor = BrutalWhite,
                        shadowOffset = BrutalTokens.ShadowMedium,
                        cornerRadius = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_bank_picker_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val currentBank = selectedBank
                            if (currentBank != null) {
                                BankLogoBadge(bank = currentBank, size = 40.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = currentBank.shortName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrutalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = currentBank.fullName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BrutalYellow)
                                        .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalance,
                                        contentDescription = null,
                                        tint = BrutalInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Pilih dari ${IndonesianBankCatalog.allBanks.size} Bank Indonesia",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrutalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "BUMN, Swasta, Digital, Syariah, BPD & Asing",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Buka daftar bank",
                                tint = BrutalInk
                            )
                        }
                    }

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
                                shape = RoundedCornerShape(10.dp),
                                color = if (isPicked) BrutalYellow else BrutalWhite,
                                border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                                modifier = Modifier.testTag("quick_bank_${bank.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BankLogoBadge(bank = bank, size = 22.dp)
                                    Text(
                                        text = bank.shortName,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BrutalInk,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = { showBankPicker = true },
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonPrimary,
                            border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                            modifier = Modifier.testTag("quick_bank_all")
                        ) {
                            Text(
                                text = "Semua (${IndonesianBankCatalog.allBanks.size})…",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrutalWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // 2B. Indonesian E-Wallet Picker (Searchable + Brand Icons)
            if (selectedType == WalletType.EWALLET) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih E-Wallet di Indonesia",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrutalInk
                    )

                    VlynciaSurfaceCard(
                        onClick = { showEWalletPicker = true },
                        containerColor = BrutalWhite,
                        shadowOffset = BrutalTokens.ShadowMedium,
                        cornerRadius = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_ewallet_picker_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val currentEW = selectedEWallet
                            if (currentEW != null) {
                                EWalletLogoBadge(eWallet = currentEW, size = 40.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = currentEW.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrutalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = currentEW.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BrutalMintFill)
                                        .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = BrutalInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Cari & Pilih E-Wallet Indonesia",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrutalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "GoPay, OVO, DANA, ShopeePay, LinkAja, dll.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Buka daftar e-wallet",
                                tint = BrutalInk
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickPopularEWallets.forEach { ew ->
                            val isPicked = selectedEWallet?.id == ew.id
                            Surface(
                                onClick = { applySelectedEWallet(ew) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isPicked) BrutalYellow else BrutalWhite,
                                border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                                modifier = Modifier.testTag("quick_ewallet_${ew.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    EWalletLogoBadge(eWallet = ew, size = 22.dp)
                                    Text(
                                        text = ew.name,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BrutalInk,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = { showEWalletPicker = true },
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonPrimary,
                            border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
                            modifier = Modifier.testTag("quick_ewallet_all")
                        ) {
                            Text(
                                text = "Semua (${IndonesianEWalletCatalog.allEWallets.size})…",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrutalWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // 3. Wallet Name Input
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
                            WalletType.EWALLET -> "Nama E-Wallet (mis. GoPay Pribadi)"
                            WalletType.CASH -> "Nama Dompet (mis. Dompet Tunai)"
                        }
                    )
                },
                singleLine = true,
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("Nama dompet wajib diisi") }
                } else null,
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
                    .testTag("wallet_name_input")
            )

            // 4. Account Number / Phone Number Input (Right below Name for Bank & E-Wallet)
            if (selectedType == WalletType.BANK || selectedType == WalletType.EWALLET) {
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { raw ->
                        accountNumber = raw.filter { it.isDigit() }.take(24)
                    },
                    label = {
                        Text(
                            if (selectedType == WalletType.BANK) {
                                "Nomor Rekening"
                            } else {
                                "Nomor HP / Nomor Akun"
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            if (selectedType == WalletType.BANK) {
                                "Masukkan nomor rekening Anda…"
                            } else {
                                "Mis. 081234567890"
                            },
                            color = MutedSilver
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (selectedType == WalletType.EWALLET) {
                            KeyboardType.Phone
                        } else {
                            KeyboardType.Number
                        }
                    ),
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
                        .testTag("wallet_account_number_input")
                )
            }

            // 5. Balance Input
            OutlinedTextField(
                value = balanceText,
                onValueChange = { input ->
                    balanceText = CurrencyFormatter.formatInputGrouping(input)
                },
                label = { Text(if (initialWallet == null) "Saldo Awal (Rp)" else "Saldo Saat Ini (Rp)") },
                prefix = { Text("Rp ", style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold), color = BrutalInk) },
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
                    .testTag("wallet_balance_input")
            )

            // 6. Accent Color Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Warna Aksen",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrutalInk
                )
                val paletteOptions = remember(selectedBank, selectedEWallet) {
                    val base = IconCatalog.accentPalette.toMutableList()
                    val brandHex = selectedBank?.brandHex ?: selectedEWallet?.brandHex
                    if (brandHex != null && brandHex !in base) base.add(0, brandHex)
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
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 2.dp,
                                    color = BrutalInk,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = BrutalWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 7. Save CTA
            BrutalActionButton(
                text = if (initialWallet == null) "Simpan Dompet" else "Simpan Perubahan",
                onClick = {
                    if (name.trim().isEmpty()) {
                        nameError = true
                    } else {
                        val iconKey = when {
                            selectedType == WalletType.BANK && selectedBank != null -> selectedBank!!.iconKey
                            selectedType == WalletType.EWALLET && selectedEWallet != null -> selectedEWallet!!.iconKey
                            else -> selectedType.defaultIconKey
                        }
                        onSave(
                            initialWallet?.id ?: 0L,
                            name.trim(),
                            selectedType,
                            CurrencyFormatter.parseRupiahInput(balanceText),
                            selectedColorHex,
                            iconKey,
                            if (selectedType == WalletType.CASH) "" else accountNumber.trim()
                        )
                    }
                },
                containerColor = CrimsonPrimary,
                contentColor = BrutalWhite,
                height = 52.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wallet_dialog_save_button")
            )
            Spacer(Modifier.height(8.dp))
        }
    }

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

    if (showEWalletPicker) {
        IndonesianEWalletPickerSheet(
            selectedEWalletId = selectedEWallet?.id,
            onDismiss = { showEWalletPicker = false },
            onSelectEWallet = { ew ->
                applySelectedEWallet(ew)
                showEWalletPicker = false
            }
        )
    }
}
