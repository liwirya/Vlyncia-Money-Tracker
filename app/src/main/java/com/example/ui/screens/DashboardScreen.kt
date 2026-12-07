package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.ui.VlynciaUiState
import com.example.ui.components.BrutalProgressBar
import com.example.ui.components.BrutalTokens
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.components.WalletIconBadge
import com.example.ui.components.brutalShadow
import com.example.ui.theme.BrutalBlueFill
import com.example.ui.theme.BrutalBlueSoft
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoHeroStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseExpense
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper

@Composable
fun DashboardScreen(
    state: VlynciaUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onQuickAddClick: (TransactionType) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onWalletClick: (WalletEntity) -> Unit,
    onAddWalletClick: () -> Unit,
    onManageWalletsClick: () -> Unit,
    onOpenCardsClick: () -> Unit,
    onOpenBudgetsClick: () -> Unit,
    onOpenGoalsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // 1. Neo-Brutalist Brand Header + Month Switcher + Privacy Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val avatarShape = RoundedCornerShape(11.dp)
                    Box(
                        modifier = Modifier
                            .brutalShadow(cornerRadius = 11.dp, shadowOffset = BrutalTokens.ShadowMedium)
                            .size(40.dp)
                            .clip(avatarShape)
                            .border(BrutalTokens.BorderCard, BrutalInk, avatarShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.vlyncia_avatar),
                            contentDescription = stringResource(R.string.cd_vlyncia_avatar),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = stringResource(R.string.brand_short).uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            ),
                            color = BrutalInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Money Tracker",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MonthSelectorPill(
                        monthKey = state.selectedMonthKey,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth
                    )
                    val toggleShape = RoundedCornerShape(11.dp)
                    Box(
                        modifier = Modifier
                            .brutalShadow(cornerRadius = 11.dp, shadowOffset = BrutalTokens.ShadowMedium)
                            .size(40.dp)
                            .clip(toggleShape)
                            .background(BrutalWhite)
                            .border(BrutalTokens.BorderCard, BrutalInk, toggleShape)
                            .clickable(onClick = onTogglePrivacy)
                            .testTag("toggle_privacy_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isBalanceHidden) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = stringResource(R.string.action_toggle_privacy),
                            tint = BrutalInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 2. Hero Net Balance Card (Vivid Neo-Brutalist Butter Yellow) + Quick Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HeroBalanceCard(
                    totalBalance = state.totalBalance,
                    monthlyIncome = state.monthlyIncome,
                    monthlyExpense = state.monthlyExpense,
                    monthLabel = DateTimeHelper.formatMonthFull(state.selectedMonthKey),
                    isHidden = state.isBalanceHidden
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "Pengeluaran",
                        icon = Icons.Rounded.ArrowUpward,
                        tileBg = RoseContainer,
                        badgeBg = CrimsonPrimary,
                        iconTint = BrutalWhite,
                        onClick = { onQuickAddClick(TransactionType.EXPENSE) },
                        testTag = "quick_action_expense",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = "Pemasukan",
                        icon = Icons.Rounded.ArrowDownward,
                        tileBg = EmeraldContainer,
                        badgeBg = BrutalMintFill,
                        iconTint = BrutalInk,
                        onClick = { onQuickAddClick(TransactionType.INCOME) },
                        testTag = "quick_action_income",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = "Transfer",
                        icon = Icons.Rounded.SwapHoriz,
                        tileBg = BrutalBlueSoft,
                        badgeBg = BrutalBlueFill,
                        iconTint = BrutalInk,
                        onClick = { onQuickAddClick(TransactionType.TRANSFER) },
                        testTag = "quick_action_transfer",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Multi-Wallet Uniform Carousel + Bank Cards Shortcut
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.label_wallets),
                    actionLabel = stringResource(R.string.action_manage_wallets),
                    onActionClick = onManageWalletsClick,
                    actionTestTag = "manage_wallets_button"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(state.wallets, key = { it.id }) { wallet ->
                        WalletCarouselCard(
                            wallet = wallet,
                            isHidden = state.isBalanceHidden,
                            onClick = { onWalletClick(wallet) }
                        )
                    }
                    item(key = "add_wallet_card") {
                        AddWalletCard(onClick = onAddWalletClick)
                    }
                }

                // Quick Shortcut to Kartu Bank & Biaya Admin Bulanan section
                BankCardsQuickBanner(
                    cardCount = state.bankWallets.size,
                    totalBankBalance = state.totalBankBalance,
                    totalMonthlyAdminFees = state.totalMonthlyAdminFees,
                    isHidden = state.isBalanceHidden,
                    onClick = onOpenCardsClick
                )
            }
        }

        // 4. Equal-Height Budget & Savings Goal Overview Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BudgetQuickCard(
                    spent = state.totalBudgetSpent,
                    limit = state.totalBudgetLimit,
                    isHidden = state.isBalanceHidden,
                    onClick = onOpenBudgetsClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                GoalsQuickCard(
                    saved = state.totalGoalsSaved,
                    target = state.totalGoalsTarget,
                    goalCount = state.savingsGoals.size,
                    isHidden = state.isBalanceHidden,
                    onClick = onOpenGoalsClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        // 5. Recent Activity Feed
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.label_recent_transactions),
                    actionLabel = if (state.recentTransactions.isNotEmpty()) {
                        stringResource(R.string.action_see_all)
                    } else null,
                    onActionClick = onSeeAllTransactionsClick,
                    actionTestTag = "see_all_transactions_button"
                )

                if (state.recentTransactions.isEmpty()) {
                    EmptyStatePanel(
                        icon = Icons.Rounded.ReceiptLong,
                        title = stringResource(R.string.empty_transactions_title),
                        description = stringResource(R.string.empty_transactions_desc),
                        ctaLabel = stringResource(R.string.action_add_transaction),
                        onCtaClick = { onQuickAddClick(TransactionType.EXPENSE) },
                        ctaTestTag = "empty_add_transaction_button"
                    )
                } else {
                    VlynciaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        state.recentTransactions.forEachIndexed { index, tx ->
                            TransactionRowItem(
                                transaction = tx,
                                walletsById = state.walletsById,
                                isBalanceHidden = state.isBalanceHidden,
                                onClick = { onTransactionClick(tx) },
                                modifier = Modifier.testTag("recent_tx_${tx.id}")
                            )
                            if (index < state.recentTransactions.lastIndex) {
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
        }
    }
}

@Composable
private fun HeroBalanceCard(
    totalBalance: Long,
    monthlyIncome: Long,
    monthlyExpense: Long,
    monthLabel: String,
    isHidden: Boolean
) {
    // Rumus wajib: Total Saldo Bersih = Total Pemasukan - Total Pengeluaran
    val netBalance = monthlyIncome - monthlyExpense
    val statusLabel = when {
        netBalance < 0L -> "Defisit"
        netBalance > 0L -> "Surplus"
        else -> "Seimbang"
    }
    val pillBg = when {
        netBalance < 0L -> CrimsonPrimary
        netBalance > 0L -> BrutalMintFill
        else -> BrutalSand
    }
    val pillFg = if (netBalance < 0L) BrutalWhite else BrutalInk
    val netValueColor = when {
        netBalance < 0L -> RoseExpense
        netBalance > 0L -> EmeraldIncome
        else -> BrutalInk
    }

    VlynciaSurfaceCard(
        containerColor = BrutalYellow,
        borderWidth = BrutalTokens.BorderCard,
        shadowOffset = BrutalTokens.ShadowCard,
        cornerRadius = 16.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_total_balance).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    ),
                    color = BrutalInk,
                    maxLines = 1
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = pillBg,
                    border = BorderStroke(1.75.dp, BrutalInk)
                ) {
                    Text(
                        text = if (isHidden) "••••" else statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = pillFg,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = CurrencyFormatter.formatRupiah(
                        amount = netBalance,
                        hidden = isHidden,
                        showPlusSign = true
                    ),
                    style = MonoHeroStyle.copy(fontSize = 30.sp, fontWeight = FontWeight.ExtraBold),
                    color = netValueColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("hero_total_balance")
                )
                Text(
                    text = "Pemasukan − Pengeluaran • $monthLabel",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = BrutalInk.copy(alpha = 0.76f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Metrik terpisah: Total Aset / Total Saldo Semua Dompet (Tunai + Bank + E-Wallet)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = BrutalWhite,
                border = BorderStroke(BrutalTokens.BorderControl, BrutalInk)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(BrutalBlueSoft)
                                .border(1.25.dp, BrutalInk, RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = BrutalInk,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.label_total_assets),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MutedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = CurrencyFormatter.formatRupiah(totalBalance, hidden = isHidden),
                        style = MonoBodyStyle.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (totalBalance < 0L) RoseExpense else BrutalInk,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.testTag("hero_total_assets")
                    )
                }
            }

            HorizontalDivider(color = BrutalInk, thickness = 2.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroCashflowMiniBox(
                    label = stringResource(R.string.label_income),
                    amount = CurrencyFormatter.formatRupiah(monthlyIncome, hidden = isHidden),
                    badgeColor = BrutalMintFill,
                    amountColor = EmeraldIncome,
                    icon = Icons.Rounded.ArrowDownward,
                    modifier = Modifier.weight(1f)
                )
                HeroCashflowMiniBox(
                    label = stringResource(R.string.label_expense),
                    amount = CurrencyFormatter.formatRupiah(monthlyExpense, hidden = isHidden),
                    badgeColor = CrimsonPrimary,
                    amountColor = RoseExpense,
                    icon = Icons.Rounded.ArrowUpward,
                    iconTint = BrutalWhite,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BankCardsQuickBanner(
    cardCount: Int,
    totalBankBalance: Long,
    totalMonthlyAdminFees: Long,
    isHidden: Boolean,
    onClick: () -> Unit
) {
    VlynciaSurfaceCard(
        onClick = onClick,
        containerColor = BrutalBlueSoft,
        shadowOffset = 3.dp,
        cornerRadius = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("open_bank_cards_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(BrutalBlueFill)
                        .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CreditCard,
                        contentDescription = stringResource(R.string.label_bank_cards),
                        tint = BrutalInk,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${stringResource(R.string.label_bank_cards)} ($cardCount)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = if (cardCount == 0) {
                        "Kelola kartu debit & potongan biaya admin bulanan"
                    } else if (totalMonthlyAdminFees > 0L) {
                        "Saldo ${CurrencyFormatter.formatRupiah(totalBankBalance, hidden = isHidden)} • Admin ${CurrencyFormatter.formatCompactRupiah(totalMonthlyAdminFees)}/bln"
                    } else {
                        "Saldo ${CurrencyFormatter.formatRupiah(totalBankBalance, hidden = isHidden)} • Bebas biaya admin"
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MutedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = BrutalWhite,
                border = BorderStroke(1.5.dp, BrutalInk)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_open_cards),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrutalInk,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = BrutalInk,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCashflowMiniBox(
    label: String,
    amount: String,
    badgeColor: Color,
    amountColor: Color,
    icon: ImageVector,
    iconTint: Color = BrutalInk,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = BrutalWhite,
        border = BorderStroke(BrutalTokens.BorderControl, BrutalInk)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor)
                        .border(1.25.dp, BrutalInk, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MutedSilver,
                    maxLines = 1
                )
            }
            Text(
                text = amount,
                style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold),
                color = amountColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tileBg: Color,
    badgeBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    VlynciaSurfaceCard(
        onClick = onClick,
        containerColor = tileBg,
        shadowOffset = 3.dp,
        cornerRadius = 12.dp,
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(badgeBg)
                    .border(1.75.dp, BrutalInk, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = BrutalInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WalletCarouselCard(
    wallet: WalletEntity,
    isHidden: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(wallet.accentHex)
    val typeBadge = when (wallet.walletType) {
        WalletType.BANK -> wallet.cardNetwork.ifBlank { "Bank" }
        WalletType.EWALLET -> "E-Wallet"
        WalletType.CASH -> "Tunai"
    }

    VlynciaSurfaceCard(
        onClick = onClick,
        containerColor = BrutalWhite,
        shadowOffset = 4.dp,
        cornerRadius = 14.dp,
        modifier = Modifier
            .width(172.dp)
            .height(132.dp)
            .testTag("wallet_card_${wallet.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Bold Neo-Brutalist color accent header bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(accent)
            )
            HorizontalDivider(color = BrutalInk, thickness = BrutalTokens.BorderControl)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 13.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WalletIconBadge(wallet = wallet, size = 34.dp)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BrutalSand,
                        border = BorderStroke(1.25.dp, BrutalInk)
                    ) {
                        Text(
                            text = typeBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrutalInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = wallet.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (wallet.accountNumber.isNotBlank()) {
                        Text(
                            text = wallet.accountNumber,
                            style = MonoSmallStyle,
                            color = MutedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatRupiah(wallet.balance, hidden = isHidden),
                        style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold),
                        color = if (wallet.balance < 0L) RoseExpense else BrutalInk,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AddWalletCard(onClick: () -> Unit) {
    VlynciaSurfaceCard(
        onClick = onClick,
        containerColor = BrutalSand,
        shadowOffset = 4.dp,
        cornerRadius = 14.dp,
        modifier = Modifier
            .width(114.dp)
            .height(130.dp)
            .testTag("add_wallet_carousel_button")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrutalYellow)
                    .border(2.dp, BrutalInk, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.action_add_wallet),
                    tint = BrutalInk,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tambah",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = BrutalInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BudgetQuickCard(
    spent: Long,
    limit: Long,
    isHidden: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rawRatio = if (limit > 0L) (spent.toFloat() / limit.toFloat()) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 280f),
        label = "budget_quick_progress"
    )
    val barColor = when {
        rawRatio > 1f -> CrimsonPrimary
        rawRatio >= 0.8f -> BrutalYellow
        else -> BrutalMintFill
    }

    VlynciaSurfaceCard(
        onClick = onClick,
        containerColor = BrutalWhite,
        modifier = modifier.testTag("quick_budget_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CrimsonContainer)
                        .border(1.5.dp, BrutalInk, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PieChart,
                        contentDescription = null,
                        tint = BrutalInk,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "Anggaran",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk,
                    maxLines = 1
                )
            }

            if (limit > 0L) {
                Text(
                    text = "${(rawRatio * 100).toInt()}% terpakai",
                    style = MonoTitleStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    color = if (rawRatio > 1f) RoseExpense else BrutalInk,
                    maxLines = 1
                )
                BrutalProgressBar(
                    progress = animatedProgress,
                    fillColor = barColor,
                    height = 10.dp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (isHidden) "Rp ••• / Rp •••" else "${CurrencyFormatter.formatCompactRupiah(spent)} / ${CurrencyFormatter.formatCompactRupiah(limit)}",
                    style = MonoSmallStyle,
                    color = MutedSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = "Belum diatur",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk,
                    maxLines = 1
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Pasang batas belanja bulanan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GoalsQuickCard(
    saved: Long,
    target: Long,
    goalCount: Int,
    isHidden: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rawRatio = if (target > 0L) (saved.toFloat() / target.toFloat()) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 280f),
        label = "goals_quick_progress"
    )

    VlynciaSurfaceCard(
        onClick = onClick,
        containerColor = BrutalWhite,
        modifier = modifier.testTag("quick_goals_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrutalMintFill)
                        .border(1.5.dp, BrutalInk, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = BrutalInk,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "Tabungan",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk,
                    maxLines = 1
                )
            }

            if (goalCount > 0 && target > 0L) {
                Text(
                    text = "${(rawRatio * 100).toInt()}% • $goalCount target",
                    style = MonoTitleStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    color = EmeraldIncome,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                BrutalProgressBar(
                    progress = animatedProgress,
                    fillColor = BrutalMintFill,
                    height = 10.dp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (isHidden) "Rp •••" else CurrencyFormatter.formatCompactRupiah(saved),
                    style = MonoSmallStyle,
                    color = MutedSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = "0 Target",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk,
                    maxLines = 1
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Tambah target + foto impian",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
