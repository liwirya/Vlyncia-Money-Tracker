package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.BankGroup
import com.example.data.model.IconCatalog
import com.example.data.model.IndonesianBank
import com.example.data.model.IndonesianBankCatalog
import com.example.data.model.IndonesianEWallet
import com.example.data.model.IndonesianEWalletCatalog
import com.example.data.model.WalletEntity
import com.example.ui.theme.BrutalCanvas
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MutedSilver

@Composable
fun BankLogoBadge(
    bank: IndonesianBank,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.24f)
    val context = LocalContext.current

    val request = remember(bank.logoUrl) {
        ImageRequest.Builder(context)
            .data(bank.logoUrl)
            .crossfade(true)
            .build()
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(BrutalWhite)
            .border(BrutalTokens.BorderControl, BrutalInk, shape),
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = request,
            contentDescription = "Logo ${bank.fullName}",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.14f),
            loading = {
                BrandMonogramFallback(monogram = bank.monogram, brandHex = bank.brandHex, size = size)
            },
            error = {
                BrandMonogramFallback(monogram = bank.monogram, brandHex = bank.brandHex, size = size)
            }
        )
    }
}

@Composable
fun EWalletLogoBadge(
    eWallet: IndonesianEWallet,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.24f)
    val context = LocalContext.current
    val logoUrl = eWallet.logoUrl

    if (eWallet.isOther || logoUrl == null) {
        val brandColor = Color(eWallet.brandHex)
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(brandColor.copy(alpha = 0.25f))
                .border(BrutalTokens.BorderControl, BrutalInk, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = eWallet.name,
                tint = BrutalInk,
                modifier = Modifier.size(size * 0.54f)
            )
        }
        return
    }

    val request = remember(logoUrl) {
        ImageRequest.Builder(context)
            .data(logoUrl)
            .crossfade(true)
            .build()
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(BrutalWhite)
            .border(BrutalTokens.BorderControl, BrutalInk, shape),
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = request,
            contentDescription = "Logo ${eWallet.name}",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.14f),
            loading = {
                BrandMonogramFallback(monogram = eWallet.monogram, brandHex = eWallet.brandHex, size = size)
            },
            error = {
                BrandMonogramFallback(monogram = eWallet.monogram, brandHex = eWallet.brandHex, size = size)
            }
        )
    }
}

@Composable
private fun BrandMonogramFallback(
    monogram: String,
    brandHex: Long,
    size: Dp
) {
    val brandColor = Color(brandHex)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(size * 0.18f))
            .background(brandColor.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = monogram.take(3),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (size <= 24.dp) 8.sp else 11.sp
            ),
            color = BrutalInk,
            maxLines = 1
        )
    }
}

@Composable
fun WalletIconBadge(
    wallet: WalletEntity,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val bank = remember(wallet.iconKey) { IndonesianBankCatalog.findByIconKey(wallet.iconKey) }
    val eWallet = remember(wallet.iconKey) { IndonesianEWalletCatalog.findByIconKey(wallet.iconKey) }
    when {
        bank != null -> BankLogoBadge(bank = bank, size = size, modifier = modifier)
        eWallet != null -> EWalletLogoBadge(eWallet = eWallet, size = size, modifier = modifier)
        else -> {
            val accent = Color(wallet.accentHex)
            val shape = RoundedCornerShape(size * 0.24f)
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(accent.copy(alpha = 0.25f))
                    .border(BrutalTokens.BorderControl, BrutalInk, shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IconCatalog.walletIcon(wallet.iconKey, wallet.walletType),
                    contentDescription = wallet.name,
                    tint = BrutalInk,
                    modifier = Modifier.size(size * 0.54f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndonesianBankPickerSheet(
    selectedBankId: String?,
    onDismiss: () -> Unit,
    onSelectBank: (IndonesianBank) -> Unit,
    title: String = "Pilih Bank di Indonesia"
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<BankGroup?>(null) }

    val filteredBanks = remember(searchQuery, selectedGroup) {
        val q = searchQuery.trim().lowercase()
        IndonesianBankCatalog.allBanks.filter { bank ->
            val matchesGroup = when (selectedGroup) {
                null -> true
                BankGroup.POPULAR -> bank.isPopular
                else -> bank.group == selectedGroup
            }
            val matchesQuery = q.isEmpty() ||
                bank.shortName.lowercase().contains(q) ||
                bank.fullName.lowercase().contains(q) ||
                bank.group.label.lowercase().contains(q)
            matchesGroup && matchesQuery
        }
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
                .fillMaxHeight(0.88f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${filteredBanks.size} dari ${IndonesianBankCatalog.allBanks.size} bank tersedia",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = BrutalInk
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text("Cari nama bank (mis. BCA, Mandiri, Jago…)", color = MutedSilver)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = BrutalInk
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus pencarian",
                                tint = BrutalInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BrutalWhite,
                    unfocusedContainerColor = BrutalWhite,
                    focusedBorderColor = BrutalInk,
                    unfocusedBorderColor = BrutalInk,
                    cursorColor = CrimsonPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bank_picker_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PickerFilterChip(
                    label = "Semua",
                    selected = selectedGroup == null,
                    onClick = { selectedGroup = null },
                    testTag = "bank_group_all"
                )
                BankGroup.entries.forEach { group ->
                    PickerFilterChip(
                        label = group.label,
                        selected = selectedGroup == group,
                        onClick = {
                            selectedGroup = if (selectedGroup == group) null else group
                        },
                        testTag = "bank_group_${group.name.lowercase()}"
                    )
                }
            }

            if (filteredBanks.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Rounded.AccountBalance,
                    title = "Bank tidak ditemukan",
                    description = "Coba cari dengan nama bank lainnya (mis. BRI, BSI, Mandiri, BCA)."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredBanks, key = { it.id }) { bank ->
                        val isSelected = bank.id == selectedBankId
                        VlynciaSurfaceCard(
                            onClick = { onSelectBank(bank) },
                            containerColor = if (isSelected) BrutalYellow else BrutalWhite,
                            shadowOffset = BrutalTokens.ShadowMedium,
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bank_option_${bank.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BankLogoBadge(bank = bank, size = 40.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bank.shortName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrutalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = bank.fullName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = BrutalSand,
                                    border = BorderStroke(1.25.dp, BrutalInk)
                                ) {
                                    Text(
                                        text = bank.group.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BrutalInk,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                if (isSelected) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Terpilih",
                                        tint = BrutalInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndonesianEWalletPickerSheet(
    selectedEWalletId: String?,
    onDismiss: () -> Unit,
    onSelectEWallet: (IndonesianEWallet) -> Unit,
    title: String = "Pilih E-Wallet Indonesia"
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val filteredEWallets = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        IndonesianEWalletCatalog.allEWallets.filter { ew ->
            q.isEmpty() ||
                ew.name.lowercase().contains(q) ||
                ew.subtitle.lowercase().contains(q)
        }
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
                .fillMaxHeight(0.84f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${filteredEWallets.size} pilihan e-wallet tersedia",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = BrutalInk
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text("Cari e-wallet (mis. GoPay, OVO, DANA, ShopeePay…)", color = MutedSilver)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = BrutalInk
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus pencarian",
                                tint = BrutalInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BrutalWhite,
                    unfocusedContainerColor = BrutalWhite,
                    focusedBorderColor = BrutalInk,
                    unfocusedBorderColor = BrutalInk,
                    cursorColor = CrimsonPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ewallet_picker_search_input")
            )

            if (filteredEWallets.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "E-Wallet tidak ditemukan",
                    description = "Coba cari nama lain atau pilih opsi \"Lainnya\"."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredEWallets, key = { it.id }) { ew ->
                        val isSelected = ew.id == selectedEWalletId
                        VlynciaSurfaceCard(
                            onClick = { onSelectEWallet(ew) },
                            containerColor = if (isSelected) BrutalYellow else BrutalWhite,
                            shadowOffset = BrutalTokens.ShadowMedium,
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ewallet_option_${ew.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EWalletLogoBadge(eWallet = ew, size = 40.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ew.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrutalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = ew.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Terpilih",
                                        tint = BrutalInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun PickerFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = BrutalWhite,
            labelColor = BrutalInk,
            selectedContainerColor = BrutalYellow,
            selectedLabelColor = BrutalInk
        ),
        border = BorderStroke(BrutalTokens.BorderControl, BrutalInk),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag(testTag)
    )
}
