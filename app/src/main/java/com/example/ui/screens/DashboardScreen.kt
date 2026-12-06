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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.IconCatalog
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.ui.VlynciaUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.components.WalletIconBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoHeroStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseExpense
import com.example.ui.theme.SilverInk
import com.example.ui.theme.VelvetSurface
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper

@Composable
fun DashboardScreen(
    state: VlynciaUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onAddTransactionClick: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onWalletClick: (WalletEntity) -> Unit,
    onAddWalletClick: () -> Unit,
    onManageWalletsClick: () -> Unit,
    onOpenBudgetsClick: () -> Unit,
    onOpenGoalsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Personal Brand Header + Month Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.8.dp,
                                    brush = Brush.linearGradient(
                                        listOf(CrimsonGlow, MoonlightSilver.copy(alpha = 0.7f))
                                    ),
                                    shape = CircleShape
                                )
                                .padding(2.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.vlyncia_avatar),
                                contentDescription = stringResource(R.string.cd_vlyncia_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.brand_short),
                                style = MaterialTheme.typography.titleLarge,
                                color = SilverInk
                            )
                            Text(
                                text = stringResource(R.string.brand_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                    }

                    IconButton(
                        onClick = onTogglePrivacy,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(ElevatedSlate)
                            .border(1.dp, HairlineBorder, CircleShape)
                            .testTag("toggle_privacy_button")
                    ) {
                        Icon(
                            imageVector = if (state.isBalanceHidden) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = stringResource(R.string.action_toggle_privacy),
                            tint = MoonlightSilver,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MonthSelectorPill(
                        monthKey = state.selectedMonthKey,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = ElevatedSlate,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            text = "IDR • Offline",
                            style = MonoSmallStyle,
                            color = MoonlightSilver,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // 2. Hero Net Balance Card with Atmospheric Crimson Glow
        item {
            HeroBalanceCard(
                totalBalance = state.totalBalance,
                monthlyIncome = state.monthlyIncome,
                monthlyExpense = state.monthlyExpense,
                monthLabel = DateTimeHelper.formatMonthFull(state.selectedMonthKey),
                isHidden = state.isBalanceHidden
            )
        }

        // 3. Multi-Wallet Horizontal Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.label_wallets),
                    actionLabel = stringResource(R.string.action_manage_wallets),
                    onActionClick = onManageWalletsClick,
                    actionTestTag = "manage_wallets_button"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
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
            }
        }

        // 4. Budget & Savings Goal Quick Overview Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BudgetQuickCard(
                    spent = state.totalBudgetSpent,
                    limit = state.totalBudgetLimit,
                    isHidden = state.isBalanceHidden,
                    onClick = onOpenBudgetsClick,
                    modifier = Modifier.weight(1f)
                )
                GoalsQuickCard(
                    saved = state.totalGoalsSaved,
                    target = state.totalGoalsTarget,
                    goalCount = state.savingsGoals.size,
                    isHidden = state.isBalanceHidden,
                    onClick = onOpenGoalsClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 5. Recent Transactions Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        onCtaClick = onAddTransactionClick,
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
                                    color = HairlineBorder.copy(alpha = 0.65f),
                                    thickness = 0.75.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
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
    val net = monthlyIncome - monthlyExpense
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF231119),
                        Color(0xFF17131E),
                        Color(0xFF131118)
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CrimsonPrimary.copy(alpha = 0.36f),
                            CrimsonDeep.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.12f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.92f, size.height * 0.12f)
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        CrimsonGlow.copy(alpha = 0.5f),
                        HairlineBorder,
                        MoonlightSilver.copy(alpha = 0.18f)
                    )
                ),
                shape = shape
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_total_balance).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                    color = MoonlightSilver
                )
                val netColor = if (net >= 0L) EmeraldIncome else RoseExpense
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = netColor.copy(alpha = 0.15f),
                    border = BorderStroke(0.75.dp, netColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = if (isHidden) "••••" else CurrencyFormatter.formatRupiah(
                            amount = net,
                            hidden = false,
                            showPlusSign = true
                        ),
                        style = MonoSmallStyle,
                        color = netColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = CurrencyFormatter.formatRupiah(totalBalance, hidden = isHidden),
                    style = MonoHeroStyle,
                    color = SilverInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("hero_total_balance")
                )
                Text(
                    text = "Ringkasan arus kas $monthLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroFlowPill(
                    label = stringResource(R.string.label_income),
                    amount = CurrencyFormatter.formatRupiah(monthlyIncome, hidden = isHidden),
                    accentColor = EmeraldIncome,
                    badgeBg = EmeraldContainer,
                    icon = Icons.Rounded.ArrowDownward,
                    modifier = Modifier.weight(1f)
                )
                HeroFlowPill(
                    label = stringResource(R.string.label_expense),
                    amount = CurrencyFormatter.formatRupiah(monthlyExpense, hidden = isHidden),
                    accentColor = RoseExpense,
                    badgeBg = RoseContainer,
                    icon = Icons.Rounded.ArrowUpward,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroFlowPill(
    label: String,
    amount: String,
    accentColor: Color,
    badgeBg: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ObsidianVoid.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver
                )
                Text(
                    text = amount,
                    style = MonoBodyStyle,
                    color = SilverInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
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
    VlynciaSurfaceCard(
        onClick = onClick,
        containerColor = VelvetSurface,
        borderColor = accent.copy(alpha = 0.35f),
        modifier = Modifier
            .width(174.dp)
            .testTag("wallet_card_${wallet.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width, 0f),
                            radius = size.width * 0.85f
                        ),
                        radius = size.width * 0.85f,
                        center = Offset(size.width, 0f)
                    )
                }
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WalletIconBadge(wallet = wallet, size = 38.dp)
                    Text(
                        text = wallet.walletType.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        maxLines = 1
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = wallet.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = SilverInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(wallet.balance, hidden = isHidden),
                        style = MonoBodyStyle,
                        color = if (wallet.balance < 0L) RoseExpense else MoonlightSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AddWalletCard(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = ElevatedSlate.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .width(126.dp)
            .height(118.dp)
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
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CrimsonContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.action_add_wallet),
                    tint = CrimsonGlow,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Dompet",
                style = MaterialTheme.typography.labelLarge,
                color = MoonlightSilver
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
        rawRatio > 1f -> RoseExpense
        rawRatio >= 0.8f -> AmberWarning
        else -> CrimsonGlow
    }

    VlynciaSurfaceCard(
        onClick = onClick,
        modifier = modifier.testTag("quick_budget_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PieChart,
                    contentDescription = null,
                    tint = CrimsonGlow,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Anggaran",
                    style = MaterialTheme.typography.labelLarge,
                    color = SilverInk
                )
            }
            if (limit > 0L) {
                Text(
                    text = "${(rawRatio * 100).toInt()}% terpakai",
                    style = MonoTitleStyle.copy(fontSize = 15.sp),
                    color = barColor
                )
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = barColor,
                    trackColor = ElevatedSlate,
                    strokeCap = StrokeCap.Round
                )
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
                    style = MaterialTheme.typography.titleSmall,
                    color = MutedSilver
                )
                Text(
                    text = "Ketuk untuk pasang batas bulanan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                    maxLines = 2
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
        modifier = modifier.testTag("quick_goals_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = null,
                    tint = EmeraldIncome,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Tabungan",
                    style = MaterialTheme.typography.labelLarge,
                    color = SilverInk
                )
            }
            if (goalCount > 0 && target > 0L) {
                Text(
                    text = "${(rawRatio * 100).toInt()}% • $goalCount target",
                    style = MonoTitleStyle.copy(fontSize = 15.sp),
                    color = EmeraldIncome,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = EmeraldIncome,
                    trackColor = ElevatedSlate,
                    strokeCap = StrokeCap.Round
                )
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
                    style = MaterialTheme.typography.titleSmall,
                    color = MutedSilver
                )
                Text(
                    text = "Buat target dana darurat atau impian",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                    maxLines = 2
                )
            }
        }
    }
}
