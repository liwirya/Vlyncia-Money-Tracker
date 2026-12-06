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
import com.example.data.model.WalletEntity
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.SilverInk
import com.example.ui.theme.VelvetSurface

@Composable
fun BankLogoBadge(
    bank: IndonesianBank,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.28f)
    val brandColor = Color(bank.brandHex)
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
            .background(Color(0xFFF8FAFC))
            .border(1.dp, brandColor.copy(alpha = 0.45f), shape),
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
                BankMonogramFallback(bank = bank, size = size)
            },
            error = {
                BankMonogramFallback(bank = bank, size = size)
            }
        )
    }
}

@Composable
private fun BankMonogramFallback(
    bank: IndonesianBank,
    size: Dp
) {
    val brandColor = Color(bank.brandHex)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(size * 0.22f))
            .background(brandColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = bank.monogram.take(3),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (size <= 24.dp) 8.sp else 11.sp
            ),
            color = brandColor,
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
    if (bank != null) {
        BankLogoBadge(bank = bank, size = size, modifier = modifier)
    } else {
        val accent = Color(wallet.accentHex)
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.28f))
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = IconCatalog.walletIcon(wallet.iconKey, wallet.walletType),
                contentDescription = wallet.name,
                tint = accent,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndonesianBankPickerSheet(
    selectedBankId: String?,
    onDismiss: () -> Unit,
    onSelectBank: (IndonesianBank) -> Unit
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
                bank.code.contains(q) ||
                bank.group.label.lowercase().contains(q)
            matchesGroup && matchesQuery
        }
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
                .fillMaxHeight(0.88f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pilih Bank di Indonesia",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SilverInk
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
                        tint = MoonlightSilver
                    )
                }
            }

            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text("Cari bank atau kode (mis. BCA, 014, Jago, BJB…)", color = MutedSilver)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MutedSilver
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus pencarian",
                                tint = MoonlightSilver,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedBorderColor = CrimsonGlow,
                    unfocusedBorderColor = HairlineBorder,
                    cursorColor = CrimsonGlow
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bank_picker_search_input")
            )

            // Bank Group Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BankGroupChip(
                    label = "Semua",
                    selected = selectedGroup == null,
                    onClick = { selectedGroup = null },
                    testTag = "bank_group_all"
                )
                BankGroup.entries.forEach { group ->
                    BankGroupChip(
                        label = group.label,
                        selected = selectedGroup == group,
                        onClick = {
                            selectedGroup = if (selectedGroup == group) null else group
                        },
                        testTag = "bank_group_${group.name.lowercase()}"
                    )
                }
            }

            // Bank List
            if (filteredBanks.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Rounded.AccountBalance,
                    title = "Bank tidak ditemukan",
                    description = "Coba cari dengan nama singkat (mis. BRI, BSI, Mandiri) atau 3 digit kode bank."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredBanks, key = { it.id }) { bank ->
                        val isSelected = bank.id == selectedBankId
                        Surface(
                            onClick = { onSelectBank(bank) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) CrimsonContainer.copy(alpha = 0.55f) else ElevatedSlate,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) CrimsonGlow else HairlineBorder
                            ),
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
                                BankLogoBadge(bank = bank, size = 42.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bank.shortName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SilverInk,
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
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = VelvetSurface,
                                        border = BorderStroke(0.75.dp, HairlineBorder)
                                    ) {
                                        Text(
                                            text = bank.code,
                                            style = MonoSmallStyle,
                                            color = MoonlightSilver,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = bank.group.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSilver
                                    )
                                }
                                if (isSelected) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Terpilih",
                                        tint = CrimsonGlow,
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
private fun BankGroupChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = ElevatedSlate,
            labelColor = MutedSilver,
            selectedContainerColor = CrimsonContainer,
            selectedLabelColor = CrimsonGlow
        ),
        border = BorderStroke(1.dp, if (selected) CrimsonGlow else HairlineBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.testTag(testTag)
    )
}
