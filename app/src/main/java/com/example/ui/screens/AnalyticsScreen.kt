package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CategoryBreakdownItem
import com.example.ui.VlynciaUiState
import com.example.ui.YearlyComparisonPoint
import com.example.ui.components.AnimatedDonutChart
import com.example.ui.components.BrutalProgressBar
import com.example.ui.components.BrutalTokens
import com.example.ui.components.ChartLegendDot
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FullYearMonthlyLineChart
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SixMonthCashflowChart
import com.example.ui.components.TrendChartType
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.components.YearSelectorPill
import com.example.ui.components.YearlyComparisonBarChart
import com.example.ui.components.brutalShadow
import com.example.ui.theme.BrutalCanvas
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalSandSoft
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.BrutalYellowSoft
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseExpense
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper
import com.example.util.PdfReportConfig
import com.example.util.PdfReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AnalyticsScreen(
    state: VlynciaUiState,
    onBackToHome: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPreviousAnalyticsYear: () -> Unit,
    onNextAnalyticsYear: () -> Unit,
    onSelectAnalyticsYear: (Int) -> Unit,
    onToggleComparisonYear: (Int) -> Unit,
    onSetComparisonYears: (Set<Int>) -> Unit,
    onAddTransactionClick: () -> Unit,
    onExportMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showIncomeBreakdown by remember { mutableStateOf(false) }
    var highlightedCategoryIndex by remember(state.selectedMonthKey, showIncomeBreakdown) {
        mutableIntStateOf(-1)
    }
    var sixMonthChartType by remember { mutableStateOf(TrendChartType.BAR) }
    var showYearlyFilterDialog by remember { mutableStateOf(false) }
    var showPdfExportDialog by remember { mutableStateOf(false) }
    var pendingPdfConfig by remember { mutableStateOf<PdfReportConfig?>(null) }
    var isExportingPdf by remember { mutableStateOf(false) }

    val pdfSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val config = pendingPdfConfig
        pendingPdfConfig = null
        if (uri == null || config == null) {
            isExportingPdf = false
            return@rememberLauncherForActivityResult
        }
        isExportingPdf = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                PdfReportGenerator.writeToUri(context, uri, config)
            }
            isExportingPdf = false
            showPdfExportDialog = false
            if (result.isSuccess) {
                onExportMessage("Laporan PDF berhasil disimpan!")
            } else {
                onExportMessage("Gagal menyimpan laporan PDF. Coba lagi.")
            }
        }
    }

    var focusedComparisonYear by remember(state.selectedAnalyticsYear, state.selectedComparisonYears) {
        val defaultYear = if (state.selectedAnalyticsYear in state.selectedComparisonYears) {
            state.selectedAnalyticsYear
        } else {
            state.selectedComparisonYears.lastOrNull() ?: state.selectedAnalyticsYear
        }
        mutableIntStateOf(defaultYear)
    }

    val breakdown = if (showIncomeBreakdown) state.incomeBreakdown else state.expenseBreakdown
    val activeTotal = if (showIncomeBreakdown) state.monthlyIncome else state.monthlyExpense
    val topCategory = state.expenseBreakdown.firstOrNull()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Screen Header
        item {
            ScreenTopHeader(
                title = stringResource(R.string.nav_analytics),
                subtitle = DateTimeHelper.formatMonthFull(state.selectedMonthKey),
                trailing = {
                    MonthSelectorPill(
                        monthKey = state.selectedMonthKey,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth
                    )
                }
            )
        }

        // =====================================================================
        // URUTAN 1 (ATAS): DISTRIBUSI KATEGORI
        // =====================================================================
        item {
            VlynciaSurfaceCard(
                containerColor = BrutalWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_section_category")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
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
                            color = BrutalInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        BrutalSegmentedPair(
                            leftLabel = "Keluar",
                            rightLabel = "Masuk",
                            isRightSelected = showIncomeBreakdown,
                            leftActiveBg = CrimsonPrimary,
                            leftActiveFg = BrutalWhite,
                            rightActiveBg = BrutalMintFill,
                            rightActiveFg = BrutalInk,
                            onSelectLeft = { showIncomeBreakdown = false },
                            onSelectRight = { showIncomeBreakdown = true },
                            leftTag = "analytics_toggle_expense",
                            rightTag = "analytics_toggle_income"
                        )
                    }

                    // Compact Monthly Highlights inside Distribusi Kategori
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniStatTile(
                            icon = Icons.Rounded.Speed,
                            iconBg = BrutalYellow,
                            label = stringResource(R.string.analytics_avg_daily),
                            value = if (state.isBalanceHidden) {
                                "Rp •••"
                            } else {
                                CurrencyFormatter.formatCompactRupiah(state.avgDailyExpense)
                            },
                            subLabel = topCategory?.let { "Terbesar: ${it.category.label}" } ?: "Belum ada data",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        MiniStatTile(
                            icon = Icons.Rounded.Savings,
                            iconBg = BrutalMintFill,
                            label = stringResource(R.string.analytics_savings_rate),
                            value = state.savingsRatePercent?.let { "$it%" } ?: "—",
                            subLabel = if (state.monthlyIncome > 0L) "Dari pemasukan bln ini" else "Catat pemasukan",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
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
                        val selectedSlice = breakdown.getOrNull(highlightedCategoryIndex)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(206.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedDonutChart(
                                items = breakdown,
                                highlightedIndex = highlightedCategoryIndex,
                                modifier = Modifier.size(192.dp)
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 36.dp)
                            ) {
                                Text(
                                    text = selectedSlice?.category?.label
                                        ?: if (showIncomeBreakdown) "Total Masuk" else "Total Keluar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (state.isBalanceHidden) {
                                        "Rp •••••"
                                    } else {
                                        CurrencyFormatter.formatCompactRupiah(selectedSlice?.amount ?: activeTotal)
                                    },
                                    style = MonoTitleStyle.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrutalInk,
                                    maxLines = 1
                                )
                                if (selectedSlice != null) {
                                    Text(
                                        text = "${(selectedSlice.percentage * 100).toInt()}%",
                                        style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                        color = CrimsonPrimary
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            breakdown.forEachIndexed { index, item ->
                                val isHighlighted = highlightedCategoryIndex == index
                                CategoryBreakdownRow(
                                    item = item,
                                    isHidden = state.isBalanceHidden,
                                    highlighted = isHighlighted,
                                    onClick = {
                                        highlightedCategoryIndex = if (highlightedCategoryIndex == index) -1 else index
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // URUTAN 2A (TENGAH): TREN ARUS KAS 6 BULAN (TOGGLE BAR / LINE)
        // =====================================================================
        item {
            VlynciaSurfaceCard(
                containerColor = BrutalWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_section_6month_trend")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                text = stringResource(R.string.analytics_cashflow_trend),
                                style = MaterialTheme.typography.titleMedium,
                                color = BrutalInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "6 bulan terakhir • ketuk untuk detail",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        ChartTypeToggleSwitch(
                            selectedType = sixMonthChartType,
                            onSelectType = { sixMonthChartType = it }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChartLegendDot(
                            color = if (sixMonthChartType == TrendChartType.LINE) EmeraldIncome else BrutalMintFill,
                            label = "Pemasukan",
                            isLineIndicator = sixMonthChartType == TrendChartType.LINE
                        )
                        ChartLegendDot(
                            color = CrimsonPrimary,
                            label = "Pengeluaran",
                            isLineIndicator = sixMonthChartType == TrendChartType.LINE
                        )
                    }

                    val hasTrendData = state.sixMonthTrend.any { it.income > 0L || it.expense > 0L }
                    if (!hasTrendData) {
                        Text(
                            text = "Grafik tren 6 bulan akan terisi otomatis setelah Anda mulai mencatat pemasukan dan pengeluaran.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    } else {
                        SixMonthCashflowChart(
                            points = state.sixMonthTrend,
                            chartType = sixMonthChartType,
                            activeMonthKey = state.selectedMonthKey,
                            isHidden = state.isBalanceHidden,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // =====================================================================
        // URUTAN 2B (TENGAH): TREN ARUS KAS BULANAN (JANUARI - DESEMBER, LINE CHART ONLY)
        // =====================================================================
        item {
            VlynciaSurfaceCard(
                containerColor = BrutalWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_section_monthly_trend")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                text = stringResource(R.string.analytics_monthly_trend_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = BrutalInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Januari – Desember ${state.selectedAnalyticsYear}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        YearSelectorPill(
                            year = state.selectedAnalyticsYear,
                            onPreviousYear = onPreviousAnalyticsYear,
                            onNextYear = onNextAnalyticsYear
                        )
                    }

                    // Mini Stats: Rata-rata Pengeluaran Bulanan & Bulan Pengeluaran Tertinggi
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniStatTile(
                            icon = Icons.Rounded.CalendarMonth,
                            iconBg = BrutalYellow,
                            label = stringResource(R.string.analytics_avg_monthly_expense),
                            value = if (state.isBalanceHidden) {
                                "Rp •••"
                            } else {
                                CurrencyFormatter.formatCompactRupiah(state.avgMonthlyExpense)
                            },
                            subLabel = if (state.activeExpenseMonthsCount > 0) {
                                "Dari ${state.activeExpenseMonthsCount} bulan aktif"
                            } else {
                                "Belum ada pengeluaran"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        val highest = state.highestExpenseMonth
                        MiniStatTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            iconBg = RoseContainer,
                            label = stringResource(R.string.analytics_highest_expense_month),
                            value = if (highest != null) {
                                DateTimeHelper.formatMonthFullNameOnly(highest.monthKey)
                            } else {
                                "Belum ada"
                            },
                            subLabel = if (highest != null) {
                                if (state.isBalanceHidden) "Rp •••" else CurrencyFormatter.formatCompactRupiah(highest.expense)
                            } else {
                                "Tahun ${state.selectedAnalyticsYear}"
                            },
                            valueColor = if (highest != null) CrimsonPrimary else BrutalInk,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChartLegendDot(
                            color = EmeraldIncome,
                            label = "Pemasukan",
                            isLineIndicator = true
                        )
                        ChartLegendDot(
                            color = CrimsonPrimary,
                            label = "Pengeluaran",
                            isLineIndicator = true
                        )
                    }

                    FullYearMonthlyLineChart(
                        points = state.yearlyMonthlyTrend,
                        isHidden = state.isBalanceHidden,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // =====================================================================
        // URUTAN 3 (BAWAH): TREN TAHUNAN (PERBANDINGAN ANTAR TAHUN / YoY)
        // =====================================================================
        item {
            VlynciaSurfaceCard(
                containerColor = BrutalWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_section_yearly_trend")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                text = stringResource(R.string.analytics_yearly_trend_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = BrutalInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Pilih & bandingkan tahun secara bebas",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        val filterShape = RoundedCornerShape(BrutalTokens.RadiusControl)
                        Box(
                            modifier = Modifier
                                .brutalShadow(cornerRadius = BrutalTokens.RadiusControl, shadowOffset = 2.dp)
                                .clip(filterShape)
                                .background(BrutalYellow)
                                .border(BrutalTokens.BorderControl, BrutalInk, filterShape)
                                .clickable { showYearlyFilterDialog = true }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag("yearly_filter_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Pilih Tahun",
                                    tint = BrutalInk,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Pilih Tahun",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrutalInk,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Active Comparison Years Row (Tap to focus, X to remove, + Tahun to add/filter)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.selectedComparisonYears.forEach { year ->
                            val isFocused = year == focusedComparisonYear
                            val chipShape = RoundedCornerShape(9.dp)
                            Row(
                                modifier = Modifier
                                    .clip(chipShape)
                                    .background(if (isFocused) BrutalInk else BrutalSand)
                                    .border(BrutalTokens.BorderControl, BrutalInk, chipShape)
                                    .clickable {
                                        focusedComparisonYear = year
                                        onSelectAnalyticsYear(year)
                                    }
                                    .padding(
                                        start = 10.dp,
                                        end = if (state.selectedComparisonYears.size > 1) 6.dp else 10.dp,
                                        top = 6.dp,
                                        bottom = 6.dp
                                    )
                                    .testTag("comparison_year_chip_$year"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = year.toString(),
                                    style = MonoSmallStyle.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (isFocused) BrutalYellow else BrutalInk
                                )
                                if (state.selectedComparisonYears.size > 1) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .clickable { onToggleComparisonYear(year) }
                                            .testTag("remove_comparison_year_$year"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Hapus tahun $year",
                                            tint = if (isFocused) BrutalWhite else BrutalInk,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        val addShape = RoundedCornerShape(9.dp)
                        Row(
                            modifier = Modifier
                                .clip(addShape)
                                .background(BrutalWhite)
                                .border(BrutalTokens.BorderControl, BrutalInk, addShape)
                                .clickable { showYearlyFilterDialog = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("add_comparison_year_chip"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Tambah Tahun",
                                tint = BrutalInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Tahun",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChartLegendDot(color = BrutalMintFill, label = "Total Pemasukan")
                        ChartLegendDot(color = CrimsonPrimary, label = "Total Pengeluaran")
                    }

                    val hasAnyYearlyData = state.yearlyComparison.any { it.totalIncome > 0L || it.totalExpense > 0L }
                    if (!hasAnyYearlyData) {
                        Text(
                            text = "Belum ada transaksi pada tahun yang dipilih (${state.selectedComparisonYears.joinToString(", ")}). Pilih tahun lain atau mulai catat transaksi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    } else {
                        YearlyComparisonBarChart(
                            years = state.yearlyComparison,
                            selectedYear = focusedComparisonYear,
                            isHidden = state.isBalanceHidden,
                            onSelectYear = { yr ->
                                focusedComparisonYear = yr
                                onSelectAnalyticsYear(yr)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    HorizontalDivider(
                        color = BrutalInk.copy(alpha = 0.2f),
                        thickness = 1.5.dp
                    )

                    // Year-over-Year Detailed Comparison Cards (Newest First)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.yearlyComparison.reversed().forEach { item ->
                            val isSelected = item.year == focusedComparisonYear
                            YearlyBreakdownCard(
                                item = item,
                                isSelected = isSelected,
                                isHidden = state.isBalanceHidden,
                                onClick = {
                                    focusedComparisonYear = item.year
                                    onSelectAnalyticsYear(item.year)
                                }
                            )
                        }
                    }
                }
            }
        }

        // =====================================================================
        // BAGIAN PALING BAWAH: EXPORT LAPORAN KEUANGAN KE PDF
        // =====================================================================
        item {
            VlynciaSurfaceCard(
                containerColor = BrutalYellowSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_section_export_pdf")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CrimsonPrimary)
                                .border(BrutalTokens.BorderCard, BrutalInk, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = stringResource(R.string.action_export_pdf),
                                tint = BrutalWhite,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.analytics_export_pdf_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrutalInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BrutalWhite)
                                        .border(1.25.dp, BrutalInk, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "A4 PDF",
                                        style = MonoSmallStyle.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = BrutalInk
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.analytics_export_pdf_desc),
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = MutedSilver
                            )
                        }
                    }

                    val exportBtnShape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .brutalShadow(cornerRadius = 12.dp, shadowOffset = 3.dp)
                            .clip(exportBtnShape)
                            .background(CrimsonPrimary)
                            .border(BrutalTokens.BorderCard, BrutalInk, exportBtnShape)
                            .clickable { showPdfExportDialog = true }
                            .padding(vertical = 14.dp)
                            .testTag("analytics_export_pdf_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = BrutalWhite,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_export_pdf),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrutalWhite
                            )
                        }
                    }
                }
            }
        }
    }

    if (showYearlyFilterDialog) {
        YearlyComparisonFilterDialog(
            selectedYears = state.selectedComparisonYears.toSet(),
            onDismiss = { showYearlyFilterDialog = false },
            onApply = { chosenYears ->
                onSetComparisonYears(chosenYears)
                chosenYears.maxOrNull()?.let { latest ->
                    focusedComparisonYear = latest
                    onSelectAnalyticsYear(latest)
                }
                showYearlyFilterDialog = false
            }
        )
    }

    if (showPdfExportDialog) {
        PdfExportConfigDialog(
            defaultMonthKey = state.selectedMonthKey,
            defaultYear = state.selectedAnalyticsYear,
            allTransactions = state.allTransactions,
            isExporting = isExportingPdf,
            onDismiss = { showPdfExportDialog = false },
            onConfirmExport = { ownerName, startKey, endKey, filteredTxs ->
                val config = PdfReportConfig(
                    ownerName = ownerName,
                    startMonthKey = startKey,
                    endMonthKey = endKey,
                    transactions = filteredTxs,
                    walletsById = state.walletsById
                )
                pendingPdfConfig = config
                val fileName = PdfReportGenerator.suggestedFileName(ownerName, startKey, endKey)
                pdfSaverLauncher.launch(fileName)
            }
        )
    }
}

@Composable
private fun BrutalSegmentedPair(
    leftLabel: String,
    rightLabel: String,
    isRightSelected: Boolean,
    leftActiveBg: Color,
    leftActiveFg: Color,
    rightActiveBg: Color,
    rightActiveFg: Color,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit,
    leftTag: String,
    rightTag: String
) {
    val outerShape = RoundedCornerShape(BrutalTokens.RadiusControl)
    val innerShape = RoundedCornerShape(7.dp)
    Row(
        modifier = Modifier
            .clip(outerShape)
            .background(BrutalSand)
            .border(BrutalTokens.BorderControl, BrutalInk, outerShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(innerShape)
                .background(if (!isRightSelected) leftActiveBg else Color.Transparent)
                .clickable(onClick = onSelectLeft)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag(leftTag)
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (!isRightSelected) leftActiveFg else BrutalInk,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .clip(innerShape)
                .background(if (isRightSelected) rightActiveBg else Color.Transparent)
                .clickable(onClick = onSelectRight)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag(rightTag)
        ) {
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isRightSelected) rightActiveFg else BrutalInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ChartTypeToggleSwitch(
    selectedType: TrendChartType,
    onSelectType: (TrendChartType) -> Unit
) {
    val outerShape = RoundedCornerShape(BrutalTokens.RadiusControl)
    val innerShape = RoundedCornerShape(7.dp)
    Row(
        modifier = Modifier
            .clip(outerShape)
            .background(BrutalSand)
            .border(BrutalTokens.BorderControl, BrutalInk, outerShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        val barSelected = selectedType == TrendChartType.BAR
        val lineSelected = selectedType == TrendChartType.LINE

        Row(
            modifier = Modifier
                .clip(innerShape)
                .background(if (barSelected) BrutalYellow else Color.Transparent)
                .border(
                    width = if (barSelected) 1.dp else 0.dp,
                    color = if (barSelected) BrutalInk else Color.Transparent,
                    shape = innerShape
                )
                .clickable { onSelectType(TrendChartType.BAR) }
                .padding(horizontal = 9.dp, vertical = 6.dp)
                .testTag("six_month_toggle_bar"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = stringResource(R.string.analytics_chart_bar),
                tint = BrutalInk,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.analytics_chart_bar),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = BrutalInk,
                maxLines = 1
            )
        }

        Row(
            modifier = Modifier
                .clip(innerShape)
                .background(if (lineSelected) BrutalYellow else Color.Transparent)
                .border(
                    width = if (lineSelected) 1.dp else 0.dp,
                    color = if (lineSelected) BrutalInk else Color.Transparent,
                    shape = innerShape
                )
                .clickable { onSelectType(TrendChartType.LINE) }
                .padding(horizontal = 9.dp, vertical = 6.dp)
                .testTag("six_month_toggle_line"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ShowChart,
                contentDescription = stringResource(R.string.analytics_chart_line),
                tint = BrutalInk,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.analytics_chart_line),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = BrutalInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniStatTile(
    icon: ImageVector,
    iconBg: Color,
    label: String,
    value: String,
    subLabel: String,
    valueColor: Color = BrutalInk,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(11.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(BrutalSandSoft)
            .border(BrutalTokens.BorderControl, BrutalInk, shape)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(iconBg)
                    .border(1.25.dp, BrutalInk, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrutalInk,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            style = MonoBodyStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
            color = valueColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CategoryBreakdownRow(
    item: CategoryBreakdownItem,
    isHidden: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (highlighted) BrutalYellow else BrutalSandSoft)
            .border(BrutalTokens.BorderControl, BrutalInk, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(item.category.color.copy(alpha = 0.25f))
                    .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.category.icon,
                    contentDescription = item.category.label,
                    tint = BrutalInk,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.category.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = BrutalInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.transactionCount} transaksi",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.formatRupiah(item.amount, hidden = isHidden),
                    style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk,
                    maxLines = 1
                )
                Text(
                    text = "${(item.percentage * 100).toInt()}%",
                    style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk
                )
            }
        }
        BrutalProgressBar(
            progress = item.percentage,
            fillColor = item.category.color,
            trackColor = BrutalWhite,
            height = 9.dp
        )
    }
}

@Composable
private fun YearlyBreakdownCard(
    item: YearlyComparisonPoint,
    isSelected: Boolean,
    isHidden: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val bgColor = if (isSelected) BrutalYellowSoft else BrutalSandSoft

    val savingsRateBg = when {
        item.savingsRatePercent == null -> BrutalSand
        item.savingsRatePercent >= 20 -> BrutalMintFill
        item.savingsRatePercent >= 0 -> BrutalYellow
        else -> CrimsonPrimary
    }
    val savingsRateFg = if (item.savingsRatePercent != null && item.savingsRatePercent < 0) {
        BrutalWhite
    } else {
        BrutalInk
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(
                width = if (isSelected) BrutalTokens.BorderCard else BrutalTokens.BorderControl,
                color = BrutalInk,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(13.dp)
            .testTag("yearly_card_${item.year}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Row: Year Badge + Savings Rate % Pill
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
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (isSelected) BrutalYellow else BrutalWhite)
                        .border(1.5.dp, BrutalInk, RoundedCornerShape(7.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = item.year.toString(),
                        style = MonoBodyStyle.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrutalInk
                    )
                }
                Text(
                    text = if (item.netSavings >= 0L) "Tabungan Bersih" else "Defisit Tahunan",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSilver,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(savingsRateBg)
                    .border(1.25.dp, BrutalInk, RoundedCornerShape(7.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = item.savingsRatePercent?.let { "Savings Rate $it%" } ?: "Savings Rate —",
                    style = MonoSmallStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    color = savingsRateFg,
                    maxLines = 1
                )
            }
        }

        // Middle Row: Net Savings Hero Value + YoY Expense Change Indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    isHidden -> "Rp •••••••"
                    item.netSavings > 0L -> "+${CurrencyFormatter.formatRupiah(item.netSavings)}"
                    else -> CurrencyFormatter.formatRupiah(item.netSavings)
                },
                style = MonoTitleStyle.copy(fontWeight = FontWeight.ExtraBold),
                color = if (item.netSavings >= 0L) EmeraldIncome else RoseExpense,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))

            val expDelta = item.expenseChangePercent
            if (expDelta != null) {
                val isExpenseUp = expDelta > 0.0
                val deltaBg = if (isExpenseUp) RoseContainer else EmeraldContainer
                val deltaColor = if (isExpenseUp) RoseExpense else EmeraldIncome
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(deltaBg)
                        .border(1.25.dp, BrutalInk, RoundedCornerShape(7.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (isExpenseUp) {
                            Icons.AutoMirrored.Rounded.TrendingUp
                        } else {
                            Icons.AutoMirrored.Rounded.TrendingDown
                        },
                        contentDescription = null,
                        tint = deltaColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Keluar ${CurrencyFormatter.formatSignedPercent(expDelta)}",
                        style = MonoSmallStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                        color = deltaColor,
                        maxLines = 1
                    )
                }
            } else {
                Text(
                    text = "vs ${item.year - 1}: —",
                    style = MonoSmallStyle.copy(fontSize = 10.5.sp),
                    color = MutedSilver,
                    maxLines = 1
                )
            }
        }

        // Bottom Row: Total Pemasukan & Total Pengeluaran
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(BrutalWhite)
                .border(1.25.dp, BrutalInk, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pemasukan",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver
                )
                Text(
                    text = if (isHidden) "Rp •••" else CurrencyFormatter.formatCompactRupiah(item.totalIncome),
                    style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldIncome,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .width(1.25.dp)
                    .height(26.dp)
                    .background(BrutalInk.copy(alpha = 0.25f))
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "Pengeluaran",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver
                )
                Text(
                    text = if (isHidden) "Rp •••" else CurrencyFormatter.formatCompactRupiah(item.totalExpense),
                    style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                    color = RoseExpense,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun YearlyComparisonFilterDialog(
    selectedYears: Set<Int>,
    onDismiss: () -> Unit,
    onApply: (Set<Int>) -> Unit
) {
    val currentYear = remember { DateTimeHelper.currentYear() }
    var draftYears by remember(selectedYears) {
        mutableStateOf(selectedYears.ifEmpty { setOf(currentYear) })
    }
    var customYearText by remember { mutableStateOf("") }
    var customYearError by remember { mutableStateOf<String?>(null) }

    val availableYears = remember(currentYear, draftYears) {
        (((currentYear - 6)..(currentYear + 2)).toSet() + draftYears).sortedDescending()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BrutalCanvas,
        titleContentColor = BrutalInk,
        textContentColor = BrutalInk,
        shape = RoundedCornerShape(16.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Filter Tahun Tren Tahunan",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrutalInk
                )
                Text(
                    text = "Pilih 1 atau beberapa tahun untuk dibandingkan",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Quick Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(
                        "Tahun Ini" to setOf(currentYear),
                        "3 Thn" to setOf(currentYear - 2, currentYear - 1, currentYear),
                        "5 Thn" to ((currentYear - 4)..currentYear).toSet()
                    )
                    presets.forEach { (label, presetSet) ->
                        val isMatch = draftYears == presetSet
                        val presetShape = RoundedCornerShape(8.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(presetShape)
                                .background(if (isMatch) BrutalYellow else BrutalWhite)
                                .border(BrutalTokens.BorderControl, BrutalInk, presetShape)
                                .clickable {
                                    draftYears = presetSet
                                    customYearError = null
                                }
                                .padding(vertical = 8.dp)
                                .testTag("yearly_preset_$label"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrutalInk,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Multi-select Year Pills
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableYears.forEach { year ->
                        val active = year in draftYears
                        val pillShape = RoundedCornerShape(9.dp)
                        Row(
                            modifier = Modifier
                                .clip(pillShape)
                                .background(if (active) BrutalInk else BrutalWhite)
                                .border(BrutalTokens.BorderControl, BrutalInk, pillShape)
                                .clickable {
                                    draftYears = if (active) {
                                        if (draftYears.size > 1) draftYears - year else draftYears
                                    } else {
                                        draftYears + year
                                    }
                                }
                                .padding(horizontal = 11.dp, vertical = 7.dp)
                                .testTag("dialog_year_option_$year"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (active) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = BrutalYellow,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = year.toString(),
                                style = MonoSmallStyle.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (active) BrutalYellow else BrutalInk
                            )
                        }
                    }
                }

                // Add Any Custom Year Input (2000 - 2100)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tambah Tahun Lain (2000–2100)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrutalInk
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customYearText,
                            onValueChange = { raw ->
                                customYearText = raw.filter { it.isDigit() }.take(4)
                                customYearError = null
                            },
                            placeholder = { Text("Misal: 2021") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = BrutalWhite,
                                unfocusedContainerColor = BrutalWhite,
                                focusedBorderColor = BrutalInk,
                                unfocusedBorderColor = BrutalInk,
                                focusedTextColor = BrutalInk,
                                unfocusedTextColor = BrutalInk
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_year_input")
                        )
                        val addBtnShape = RoundedCornerShape(10.dp)
                        Box(
                            modifier = Modifier
                                .brutalShadow(cornerRadius = 10.dp, shadowOffset = 2.dp)
                                .clip(addBtnShape)
                                .background(BrutalMintFill)
                                .border(BrutalTokens.BorderControl, BrutalInk, addBtnShape)
                                .clickable {
                                    val parsed = customYearText.toIntOrNull()
                                    if (parsed == null || parsed !in 2000..2100) {
                                        customYearError = "Masukkan tahun 4 digit antara 2000–2100"
                                    } else {
                                        draftYears = draftYears + parsed
                                        customYearText = ""
                                        customYearError = null
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("custom_year_add_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tambah",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrutalInk
                            )
                        }
                    }
                    if (customYearError != null) {
                        Text(
                            text = customYearError!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonPrimary
                        )
                    }
                }
            }
        },
        dismissButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrutalWhite)
                    .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(10.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("yearly_filter_cancel"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Batal",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk
                )
            }
        },
        confirmButton = {
            val confirmShape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .brutalShadow(cornerRadius = 10.dp, shadowOffset = 2.dp)
                    .clip(confirmShape)
                    .background(BrutalYellow)
                    .border(BrutalTokens.BorderControl, BrutalInk, confirmShape)
                    .clickable { onApply(draftYears) }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("yearly_filter_apply"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Terapkan (${draftYears.size})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = BrutalInk
                )
            }
        }
    )
}

