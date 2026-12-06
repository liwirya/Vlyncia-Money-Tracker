package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.VlynciaUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.ui.theme.SilverInk
import com.example.util.CurrencyFormatter

@Composable
fun TransactionsScreen(
    state: VlynciaUiState,
    onBackToHome: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSearchChange: (String) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onWalletFilterChange: (Long?) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Month Picker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.nav_transactions),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SilverInk
                )
                MonthSelectorPill(
                    monthKey = state.selectedMonthKey,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth
                )
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_transactions_hint),
                        color = MutedSilver
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MutedSilver
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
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
                    .testTag("transactions_search_input")
            )
        }

        // Type & Wallet Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterOptionChip(
                        label = stringResource(R.string.filter_all),
                        selected = state.selectedTypeFilter == null,
                        onClick = { onTypeFilterChange(null) },
                        testTag = "filter_type_all"
                    )
                    TransactionType.entries.forEach { type ->
                        FilterOptionChip(
                            label = type.label,
                            selected = state.selectedTypeFilter == type,
                            onClick = {
                                onTypeFilterChange(if (state.selectedTypeFilter == type) null else type)
                            },
                            testTag = "filter_type_${type.name.lowercase()}"
                        )
                    }
                }

                if (state.wallets.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterOptionChip(
                            label = "Semua Dompet",
                            selected = state.selectedWalletFilterId == null,
                            onClick = { onWalletFilterChange(null) },
                            testTag = "filter_wallet_all"
                        )
                        state.wallets.forEach { wallet ->
                            FilterOptionChip(
                                label = wallet.name,
                                selected = state.selectedWalletFilterId == wallet.id,
                                onClick = {
                                    onWalletFilterChange(
                                        if (state.selectedWalletFilterId == wallet.id) null else wallet.id
                                    )
                                },
                                testTag = "filter_wallet_${wallet.id}"
                            )
                        }
                    }
                }
            }
        }

        // Grouped Transactions or Empty State
        if (state.groupedFilteredTransactions.isEmpty()) {
            item {
                val hasFilters = state.searchQuery.isNotBlank() ||
                    state.selectedTypeFilter != null ||
                    state.selectedWalletFilterId != null
                EmptyStatePanel(
                    icon = Icons.Rounded.ReceiptLong,
                    title = if (hasFilters) "Tidak ada transaksi yang cocok" else stringResource(R.string.empty_transactions_title),
                    description = if (hasFilters) {
                        "Coba ubah kata kunci pencarian atau filter dompet/jenis transaksi."
                    } else {
                        stringResource(R.string.empty_transactions_desc)
                    },
                    ctaLabel = if (!hasFilters) stringResource(R.string.action_add_transaction) else null,
                    onCtaClick = if (!hasFilters) onAddTransactionClick else null,
                    ctaTestTag = "tx_empty_add_button"
                )
            }
        } else {
            items(state.groupedFilteredTransactions, key = { it.dayKey }) { group ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = group.headerLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MoonlightSilver
                        )
                        if (group.netAmount != 0L) {
                            Text(
                                text = CurrencyFormatter.formatRupiah(
                                    amount = group.netAmount,
                                    hidden = state.isBalanceHidden,
                                    showPlusSign = true
                                ),
                                style = MonoSmallStyle,
                                color = if (group.netAmount > 0L) EmeraldIncome else RoseExpense
                            )
                        }
                    }

                    VlynciaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        group.items.forEachIndexed { index, tx ->
                            TransactionRowItem(
                                transaction = tx,
                                walletsById = state.walletsById,
                                isBalanceHidden = state.isBalanceHidden,
                                onClick = { onTransactionClick(tx) },
                                modifier = Modifier.testTag("tx_item_${tx.id}")
                            )
                            if (index < group.items.lastIndex) {
                                HorizontalDivider(
                                    color = HairlineBorder.copy(alpha = 0.65f),
                                    thickness = 0.75.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun FilterOptionChip(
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
