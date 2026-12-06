package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.VlynciaUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenTopHeader(
                title = stringResource(R.string.nav_transactions),
                trailing = {
                    MonthSelectorPill(
                        monthKey = state.selectedMonthKey,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth
                    )
                }
            )
        }

        // Neo-Brutalist Summary Strip
        item {
            VlynciaSurfaceCard(
                containerColor = BrutalWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactSummaryMetric(
                        label = "Pemasukan",
                        value = CurrencyFormatter.formatCompactRupiah(state.monthlyIncome),
                        isHidden = state.isBalanceHidden,
                        valueColor = EmeraldIncome,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .width(1.5.dp)
                            .fillMaxHeight()
                            .background(BrutalInk)
                    )
                    CompactSummaryMetric(
                        label = "Pengeluaran",
                        value = CurrencyFormatter.formatCompactRupiah(state.monthlyExpense),
                        isHidden = state.isBalanceHidden,
                        valueColor = RoseExpense,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .width(1.5.dp)
                            .fillMaxHeight()
                            .background(BrutalInk)
                    )
                    val net = state.netCashflow
                    CompactSummaryMetric(
                        label = "Selisih",
                        value = if (net > 0L) "+${CurrencyFormatter.formatCompactRupiah(net)}" else CurrencyFormatter.formatCompactRupiah(net),
                        isHidden = state.isBalanceHidden,
                        valueColor = if (net >= 0L) BrutalInk else RoseExpense,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Search & Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_transactions_hint),
                            color = MutedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = BrutalInk
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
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
                        .testTag("transactions_search_input")
                )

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
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = BrutalInk,
                            maxLines = 1
                        )
                        if (group.netAmount != 0L) {
                            Text(
                                text = CurrencyFormatter.formatRupiah(
                                    amount = group.netAmount,
                                    hidden = state.isBalanceHidden,
                                    showPlusSign = true
                                ),
                                style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                color = if (group.netAmount > 0L) EmeraldIncome else RoseExpense,
                                maxLines = 1
                            )
                        }
                    }

                    VlynciaSurfaceCard(
                        containerColor = BrutalWhite,
                        modifier = Modifier.fillMaxWidth()
                    ) {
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
                                    color = BrutalInk.copy(alpha = 0.2f),
                                    thickness = 1.5.dp,
                                    modifier = Modifier.padding(horizontal = 14.dp)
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
private fun CompactSummaryMetric(
    label: String,
    value: String,
    isHidden: Boolean,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MutedSilver,
            maxLines = 1
        )
        Text(
            text = if (isHidden) "Rp •••" else value,
            style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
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
        label = {
            Text(
                label,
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
        border = BorderStroke(1.75.dp, BrutalInk),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag(testTag)
    )
}
