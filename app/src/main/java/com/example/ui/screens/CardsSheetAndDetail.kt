package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.ui.components.BrutalActionButton
import com.example.ui.components.BrutalTokens
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.RealisticBankDebitCard
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.theme.BrutalBlueSoft
import com.example.ui.theme.BrutalCanvas
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalMintSoft
import com.example.ui.theme.BrutalRoseSoft
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper

/**
 * Content shown inside the "Kartu" tab of ManageWalletsSheet.
 * Displays summary of all bank cards + total estimated monthly admin fees + realistic debit cards.
 */
@Composable
fun BankCardsTabContent(
    bankWallets: List<WalletEntity>,
    totalBankBalance: Long,
    totalMonthlyAdminFees: Long,
    isHidden: Boolean,
    onAddBankWalletClick: () -> Unit,
    onCardClick: (WalletEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Summary Header: Total Saldo Kartu Bank & Total Estimasi Biaya Admin Bulanan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VlynciaSurfaceCard(
                containerColor = BrutalBlueSoft,
                shadowOffset = BrutalTokens.ShadowControl,
                cornerRadius = 12.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Saldo Kartu Bank",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MutedSilver,
                        maxLines = 1
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(totalBankBalance, hidden = isHidden),
                        style = MonoTitleStyle.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (totalBankBalance < 0L) RoseExpense else BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            VlynciaSurfaceCard(
                containerColor = BrutalRoseSoft,
                shadowOffset = BrutalTokens.ShadowControl,
                cornerRadius = 12.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Estimasi Admin / Bln",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MutedSilver,
                        maxLines = 1
                    )
                    Text(
                        text = if (totalMonthlyAdminFees > 0L) {
                            CurrencyFormatter.formatRupiah(totalMonthlyAdminFees, hidden = isHidden)
                        } else {
                            "Rp 0"
                        },
                        style = MonoTitleStyle.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (totalMonthlyAdminFees > 0L) RoseExpense else EmeraldIncome,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (bankWallets.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Rounded.CreditCard,
                title = "Belum ada kartu bank",
                description = "Tambahkan rekening bank untuk melihat tampilan kartu debit serta mencatat biaya admin bulanan otomatis.",
                ctaLabel = "Tambah Rekening Bank",
                onCtaClick = onAddBankWalletClick,
                ctaTestTag = "empty_add_bank_card_button"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(bankWallets, key = { it.id }) { cardWallet ->
                    RealisticBankDebitCard(
                        wallet = cardWallet,
                        globalBalanceHidden = isHidden,
                        onClick = { onCardClick(cardWallet) }
                    )
                }
                item {
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

/**
 * Modal detail sheet for a single Indonesian Bank Debit Card.
 * Displays full card preview, monthly admin fee schedule, manual trigger button,
 * edit shortcut, and card-specific admin fee history.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankCardDetailSheet(
    cardWallet: WalletEntity,
    allTransactions: List<TransactionEntity>,
    isBalanceHidden: Boolean,
    onDismiss: () -> Unit,
    onEditCardClick: (WalletEntity) -> Unit,
    onDeductAdminNowClick: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val adminHistory = remember(allTransactions, cardWallet.id) {
        allTransactions
            .filter { it.walletId == cardWallet.id && it.categoryKey == "bank_admin" }
            .sortedByDescending { it.timestamp }
    }
    val currentMonthKey = remember { DateTimeHelper.currentMonthKey() }
    val alreadyDeductedThisMonth = remember(adminHistory, cardWallet.lastAdminFeeDeductedPeriod, currentMonthKey) {
        cardWallet.lastAdminFeeDeductedPeriod >= currentMonthKey ||
            adminHistory.any { it.monthKey == currentMonthKey }
    }
    val scheduleText = remember(
        cardWallet.autoDeductAdminFee,
        cardWallet.monthlyAdminFee,
        cardWallet.adminFeeDeductionDay,
        cardWallet.lastAdminFeeDeductedPeriod
    ) {
        DateTimeHelper.nextAdminFeeScheduleText(
            autoDeductEnabled = cardWallet.autoDeductAdminFee,
            monthlyFee = cardWallet.monthlyAdminFee,
            configuredDay = cardWallet.adminFeeDeductionDay,
            lastDeductedPeriod = cardWallet.lastAdminFeeDeductedPeriod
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
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Detail Kartu Bank",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrutalInk
                    )
                    Text(
                        text = cardWallet.displayCardTitle(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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

            // Full Realistic Bank Card Preview
            RealisticBankDebitCard(
                wallet = cardWallet,
                globalBalanceHidden = isBalanceHidden,
                onClick = null
            )

            // Admin Fee Info Panel
            VlynciaSurfaceCard(
                containerColor = BrutalWhite,
                shadowOffset = BrutalTokens.ShadowMedium,
                cornerRadius = 14.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrutalYellow)
                                    .border(1.5.dp, BrutalInk, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventRepeat,
                                    contentDescription = null,
                                    tint = BrutalInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Pengaturan Biaya Admin",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrutalInk
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = if (cardWallet.autoDeductAdminFee && cardWallet.monthlyAdminFee > 0L) {
                                BrutalMintFill
                            } else {
                                BrutalSand
                            },
                            border = BorderStroke(1.25.dp, BrutalInk)
                        ) {
                            Text(
                                text = if (cardWallet.autoDeductAdminFee && cardWallet.monthlyAdminFee > 0L) {
                                    "Otomatis Aktif"
                                } else {
                                    "Manual / Nonaktif"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = BrutalInk.copy(alpha = 0.2f), thickness = 1.5.dp)

                    CardInfoRow(
                        label = "Biaya Admin / Bulan",
                        value = if (cardWallet.monthlyAdminFee > 0L) {
                            CurrencyFormatter.formatRupiah(cardWallet.monthlyAdminFee)
                        } else {
                            "Bebas Biaya Admin (Rp 0)"
                        }
                    )
                    CardInfoRow(
                        label = "Jadwal Pemotongan",
                        value = if (cardWallet.monthlyAdminFee > 0L) {
                            DateTimeHelper.formatDeductionDayLabel(cardWallet.adminFeeDeductionDay)
                        } else {
                            "-"
                        }
                    )
                    CardInfoRow(
                        label = "Status Saat Ini",
                        value = scheduleText
                    )
                }
            }

            // Action Buttons
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BrutalActionButton(
                    text = "Edit Kartu & Biaya Admin",
                    onClick = { onEditCardClick(cardWallet) },
                    containerColor = BrutalYellow,
                    contentColor = BrutalInk,
                    icon = Icons.Rounded.Edit,
                    height = 48.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_detail_edit_button")
                )

                if (cardWallet.monthlyAdminFee > 0L) {
                    BrutalActionButton(
                        text = if (alreadyDeductedThisMonth) {
                            "Sudah Terpotong Bulan Ini"
                        } else {
                            "Catat Potongan Admin Sekarang"
                        },
                        onClick = { onDeductAdminNowClick(cardWallet.id) },
                        containerColor = if (alreadyDeductedThisMonth) BrutalMintSoft else CrimsonPrimary,
                        contentColor = if (alreadyDeductedThisMonth) BrutalInk else BrutalWhite,
                        icon = Icons.Rounded.PlayArrow,
                        height = 48.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_detail_deduct_now_button")
                    )
                }
            }

            // Card-Specific Admin Fee History
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Riwayat Potongan Biaya Admin (${adminHistory.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = BrutalInk
                )
                if (adminHistory.isEmpty()) {
                    VlynciaSurfaceCard(
                        containerColor = BrutalWhite,
                        shadowOffset = BrutalTokens.ShadowControl,
                        cornerRadius = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(BrutalSand)
                                    .border(1.25.dp, BrutalInk, RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalance,
                                    contentDescription = null,
                                    tint = BrutalInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Belum ada riwayat potongan biaya admin yang tercatat untuk kartu ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                    }
                } else {
                    VlynciaSurfaceCard(
                        containerColor = BrutalWhite,
                        shadowOffset = BrutalTokens.ShadowControl,
                        cornerRadius = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            adminHistory.forEachIndexed { idx, tx ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = tx.note.ifBlank { "Biaya Admin Bulanan" },
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = BrutalInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${DateTimeHelper.formatFullDate(tx.timestamp)} • Periode ${DateTimeHelper.formatMonthFull(tx.monthKey)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSilver,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = CurrencyFormatter.formatRupiah(-tx.amount, hidden = isBalanceHidden),
                                        style = MonoBodyStyle.copy(fontWeight = FontWeight.ExtraBold),
                                        color = RoseExpense,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                if (idx < adminHistory.lastIndex) {
                                    HorizontalDivider(
                                        color = BrutalInk.copy(alpha = 0.16f),
                                        thickness = 1.25.dp,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CardInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MutedSilver,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = BrutalInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.55f)
        )
    }
}
