package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CategoryBreakdownItem
import com.example.ui.MonthlyTrendPoint
import com.example.ui.VlynciaUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.ui.theme.SilverInk
import com.example.util.CurrencyFormatter
import kotlin.math.max

@Composable
fun AnalyticsScreen(
    state: VlynciaUiState,
    onBackToHome: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    var showIncomeBreakdown by remember { mutableStateOf(false) }
    var highlightedIndex by remember(state.selectedMonthKey, showIncomeBreakdown) { mutableIntStateOf(-1) }

    val breakdown = if (showIncomeBreakdown) state.incomeBreakdown else state.expenseBreakdown
    val activeTotal = if (showIncomeBreakdown) state.monthlyIncome else state.monthlyExpense

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header + Month Picker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.analytics_title),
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

        // Insight Strip (Avg Daily, Top Category, Savings Rate)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InsightMiniCard(
                    icon = Icons.Rounded.Speed,
                    iconTint = CrimsonGlow,
                    label = stringResource(R.string.analytics_avg_daily),
                    value = if (state.isBalanceHidden) "Rp •••" else CurrencyFormatter.formatCompactRupiah(state.avgDailyExpense),
                    modifier = Modifier.weight(1f)
                )
                InsightMiniCard(
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconTint = RoseExpense,
                    label = stringResource(R.string.analytics_top_category),
                    value = state.expenseBreakdown.firstOrNull()?.category?.label ?: "—",
                    modifier = Modifier.weight(1f)
                )
                InsightMiniCard(
                    icon = Icons.Rounded.Savings,
                    iconTint = EmeraldIncome,
                    label = stringResource(R.string.analytics_savings_rate),
                    value = state.savingsRatePercent?.let { "$it%" } ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Category Donut Chart Card
        item {
            VlynciaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.analytics_category_breakdown),
                            style = MaterialTheme.typography.titleMedium,
                            color = SilverInk
                        )

                        // Expense / Income Toggle Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Row(modifier = Modifier.padding(3.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (!showIncomeBreakdown) CrimsonContainer else Color.Transparent)
                                        .clickable { showIncomeBreakdown = false }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("analytics_toggle_expense")
                                ) {
                                    Text(
                                        text = "Keluar",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (!showIncomeBreakdown) CrimsonGlow else MutedSilver
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (showIncomeBreakdown) EmeraldContainer else Color.Transparent)
                                        .clickable { showIncomeBreakdown = true }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("analytics_toggle_income")
                                ) {
                                    Text(
                                        text = "Masuk",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (showIncomeBreakdown) EmeraldIncome else MutedSilver
                                    )
                                }
                            }
                        }
                    }

                    if (breakdown.isEmpty()) {
                        EmptyStatePanel(
                            icon = Icons.Rounded.BarChart,
                            title = stringResource(R.string.empty_analytics_title),
                            description = stringResource(R.string.empty_analytics_desc),
                            ctaLabel = stringResource(R.string.action_add_transaction),
                            onCtaClick = onAddTransactionClick,
                            ctaTestTag = "analytics_empty_add_button"
                        )
                    } else {
                        val selectedSlice = breakdown.getOrNull(highlightedIndex)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedDonutChart(
                                items = breakdown,
                                highlightedIndex = highlightedIndex,
                                modifier = Modifier.size(196.dp)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = selectedSlice?.category?.label
                                        ?: if (showIncomeBreakdown) "Total Pemasukan" else "Total Pengeluaran",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSilver,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (state.isBalanceHidden) {
                                        "Rp •••••"
                                    } else {
                                        CurrencyFormatter.formatCompactRupiah(selectedSlice?.amount ?: activeTotal)
                                    },
                                    style = MonoTitleStyle,
                                    color = selectedSlice?.category?.color ?: SilverInk
                                )
                                if (selectedSlice != null) {
                                    Text(
                                        text = "${(selectedSlice.percentage * 100).toInt()}%",
                                        style = MonoSmallStyle,
                                        color = MoonlightSilver
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            breakdown.forEachIndexed { index, item ->
                                val isHighlighted = highlightedIndex == index
                                CategoryBreakdownRow(
                                    item = item,
                                    isHidden = state.isBalanceHidden,
                                    highlighted = isHighlighted,
                                    onClick = {
                                        highlightedIndex = if (highlightedIndex == index) -1 else index
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6-Month Cashflow Trend Bar Chart
        item {
            VlynciaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.analytics_cashflow_trend),
                            style = MaterialTheme.typography.titleMedium,
                            color = SilverInk
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ChartLegendDot(color = EmeraldIncome, label = "Masuk")
                            ChartLegendDot(color = CrimsonGlow, label = "Keluar")
                        }
                    }

                    val hasTrendData = state.sixMonthTrend.any { it.income > 0L || it.expense > 0L }
                    if (!hasTrendData) {
                        Text(
                            text = "Grafik tren 6 bulan akan terisi otomatis setelah Anda mulai mencatat pemasukan dan pengeluaran.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    } else {
                        SixMonthBarChart(
                            points = state.sixMonthTrend,
                            activeMonthKey = state.selectedMonthKey,
                            isHidden = state.isBalanceHidden,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    VlynciaSurfaceCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MonoBodyStyle.copy(fontSize = 13.sp),
                color = SilverInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnimatedDonutChart(
    items: List<CategoryBreakdownItem>,
    highlightedIndex: Int,
    modifier: Modifier = Modifier
) {
    val sweepAnim = remember(items) { Animatable(0f) }
    LaunchedEffect(items) {
        sweepAnim.snapTo(0f)
        sweepAnim.animateTo(1f, animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing))
    }

    Canvas(modifier = modifier) {
        val strokeWidth = 22.dp.toPx()
        val inset = strokeWidth / 2f + 4.dp.toPx()
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val topLeft = Offset(inset, inset)

        // Track ring
        drawArc(
            color = ElevatedSlate,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )

        var startAngle = -90f
        val gapDegrees = if (items.size > 1) 3f else 0f

        items.forEachIndexed { index, item ->
            val fullSweep = (item.percentage * 360f - gapDegrees).coerceAtLeast(2f)
            val animatedSweep = fullSweep * sweepAnim.value
            val isFocused = highlightedIndex == -1 || highlightedIndex == index
            val drawWidth = if (highlightedIndex == index) strokeWidth + 5.dp.toPx() else strokeWidth
            drawArc(
                color = item.category.color.copy(alpha = if (isFocused) 1f else 0.35f),
                startAngle = startAngle,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = drawWidth, cap = StrokeCap.Butt)
            )
            startAngle += item.percentage * 360f
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    item: CategoryBreakdownItem,
    isHidden: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) item.category.color.copy(alpha = 0.14f) else ElevatedSlate.copy(alpha = 0.7f),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) item.category.color.copy(alpha = 0.6f) else HairlineBorder.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(item.category.color.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.category.icon,
                        contentDescription = item.category.label,
                        tint = item.category.color,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = SilverInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.transactionCount} transaksi",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatRupiah(item.amount, hidden = isHidden),
                        style = MonoBodyStyle,
                        color = SilverInk
                    )
                    Text(
                        text = "${(item.percentage * 100).toInt()}%",
                        style = MonoSmallStyle,
                        color = item.category.color
                    )
                }
            }
            LinearProgressIndicator(
                progress = { item.percentage.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = item.category.color,
                trackColor = HairlineBorder.copy(alpha = 0.45f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun SixMonthBarChart(
    points: List<MonthlyTrendPoint>,
    activeMonthKey: String,
    isHidden: Boolean,
    modifier: Modifier = Modifier
) {
    val barAnim = remember(points) { Animatable(0f) }
    LaunchedEffect(points) {
        barAnim.snapTo(0f)
        barAnim.animateTo(1f, animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing))
    }

    val maxValue = max(
        1L,
        points.maxOfOrNull { max(it.income, it.expense) } ?: 1L
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isHidden) "Maks: Rp •••" else "Maks: ${CurrencyFormatter.formatCompactRupiah(maxValue)}",
                style = MonoSmallStyle,
                color = MutedSilver
            )
            Text(
                text = "6 bulan terakhir",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSilver
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val gridLines = 3
            for (i in 0..gridLines) {
                val y = size.height * (i.toFloat() / gridLines)
                drawLine(
                    color = HairlineBorder.copy(alpha = 0.45f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (points.isEmpty()) return@Canvas
            val groupWidth = size.width / points.size
            val barWidth = (groupWidth * 0.26f).coerceIn(8.dp.toPx(), 18.dp.toPx())
            val barGap = 4.dp.toPx()
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            points.forEachIndexed { index, pt ->
                val centerX = groupWidth * index + groupWidth / 2f
                val isCurrent = pt.monthKey == activeMonthKey
                val alpha = if (isCurrent) 1f else 0.72f

                val incomeHeight = ((pt.income.toFloat() / maxValue.toFloat()) * size.height * barAnim.value)
                    .coerceAtLeast(if (pt.income > 0L) 4.dp.toPx() else 0f)
                val expenseHeight = ((pt.expense.toFloat() / maxValue.toFloat()) * size.height * barAnim.value)
                    .coerceAtLeast(if (pt.expense > 0L) 4.dp.toPx() else 0f)

                if (incomeHeight > 0f) {
                    drawRoundRect(
                        color = EmeraldIncome.copy(alpha = alpha),
                        topLeft = Offset(centerX - barWidth - barGap / 2f, size.height - incomeHeight),
                        size = Size(barWidth, incomeHeight),
                        cornerRadius = corner
                    )
                }
                if (expenseHeight > 0f) {
                    drawRoundRect(
                        color = CrimsonGlow.copy(alpha = alpha),
                        topLeft = Offset(centerX + barGap / 2f, size.height - expenseHeight),
                        size = Size(barWidth, expenseHeight),
                        cornerRadius = corner
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                val isCurrent = pt.monthKey == activeMonthKey
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrent) CrimsonGlow else MutedSilver
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MoonlightSilver
        )
    }
}
