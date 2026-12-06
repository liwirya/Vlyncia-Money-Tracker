package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CategoryBreakdownItem
import com.example.ui.MonthlyTrendPoint
import com.example.ui.YearlyComparisonPoint
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoMicroStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.util.CurrencyFormatter
import kotlin.math.max
import kotlin.math.roundToInt

enum class TrendChartType {
    BAR, LINE
}

@Composable
fun ChartLegendDot(
    color: Color,
    label: String,
    isLineIndicator: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (isLineIndicator) {
            Box(
                modifier = Modifier
                    .width(14.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
                    .border(0.75.dp, BrutalInk, RoundedCornerShape(2.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
                    .border(1.25.dp, BrutalInk, RoundedCornerShape(3.dp))
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = BrutalInk,
            maxLines = 1
        )
    }
}

@Composable
fun AnimatedDonutChart(
    items: List<CategoryBreakdownItem>,
    highlightedIndex: Int,
    modifier: Modifier = Modifier
) {
    val sweepAnim = remember(items) { Animatable(0f) }
    LaunchedEffect(items) {
        sweepAnim.snapTo(0f)
        sweepAnim.animateTo(1f, animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing))
    }

    Canvas(modifier = modifier) {
        val strokeWidth = 24.dp.toPx()
        val inset = strokeWidth / 2f + 6.dp.toPx()
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val topLeft = Offset(inset, inset)

        drawCircle(
            color = BrutalInk,
            radius = arcSize.width / 2f + strokeWidth / 2f + 1.5.dp.toPx(),
            style = Stroke(width = 2.dp.toPx())
        )
        drawArc(
            color = BrutalSand,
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
                color = item.category.color.copy(alpha = if (isFocused) 1f else 0.32f),
                startAngle = startAngle,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = drawWidth, cap = StrokeCap.Butt)
            )
            startAngle += item.percentage * 360f
        }

        drawCircle(
            color = BrutalInk,
            radius = arcSize.width / 2f - strokeWidth / 2f - 1.dp.toPx(),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

/**
 * Interactive 6-Month Cashflow Chart supporting both Bar Chart and Line Chart modes,
 * with responsive Y-axis ticks, clean X-axis labels, and tap/hover tooltip inspection.
 */
@Composable
fun SixMonthCashflowChart(
    points: List<MonthlyTrendPoint>,
    chartType: TrendChartType,
    activeMonthKey: String,
    isHidden: Boolean,
    modifier: Modifier = Modifier
) {
    val progressAnim = remember(points, chartType) { Animatable(0f) }
    LaunchedEffect(points, chartType) {
        progressAnim.snapTo(0f)
        progressAnim.animateTo(1f, animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing))
    }

    var selectedIndex by remember(points) {
        val activeIdx = points.indexOfFirst { it.monthKey == activeMonthKey }
        mutableIntStateOf(if (activeIdx >= 0) activeIdx else (points.lastIndex).coerceAtLeast(0))
    }

    val maxValue = max(1L, points.maxOfOrNull { max(it.income, it.expense) } ?: 1L)
    val selectedPoint = points.getOrNull(selectedIndex)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (selectedPoint != null) {
            CashflowTooltipBanner(
                title = selectedPoint.fullLabel,
                income = selectedPoint.income,
                expense = selectedPoint.expense,
                isHidden = isHidden
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp),
            verticalAlignment = Alignment.Top
        ) {
            ChartYAxisColumn(
                maxValue = maxValue,
                isHidden = isHidden,
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
                    .padding(bottom = 22.dp)
            )

            Spacer(Modifier.width(6.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                if (points.isNotEmpty() && size.width > 0) {
                                    val idx = ((offset.x / size.width) * points.size)
                                        .toInt()
                                        .coerceIn(0, points.lastIndex)
                                    selectedIndex = idx
                                }
                            }
                        }
                        .pointerInput(points) {
                            detectHorizontalDragGestures { change, _ ->
                                if (points.isNotEmpty() && size.width > 0) {
                                    val idx = ((change.position.x / size.width) * points.size)
                                        .toInt()
                                        .coerceIn(0, points.lastIndex)
                                    selectedIndex = idx
                                }
                            }
                        }
                        .pointerInput(points) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    if (event.type == PointerEventType.Move) {
                                        val pos = event.changes.firstOrNull()?.position
                                        if (pos != null && points.isNotEmpty() && size.width > 0) {
                                            val idx = ((pos.x / size.width) * points.size)
                                                .toInt()
                                                .coerceIn(0, points.lastIndex)
                                            selectedIndex = idx
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    val topPad = 8.dp.toPx()
                    val plotHeight = (size.height - topPad).coerceAtLeast(1f)

                    drawHorizontalGridLines(topPad = topPad, plotHeight = plotHeight)

                    if (points.isEmpty()) return@Canvas
                    val groupWidth = size.width / points.size

                    // Selected column highlight band
                    if (selectedIndex in points.indices) {
                        val bandLeft = groupWidth * selectedIndex + 2.dp.toPx()
                        drawRoundRect(
                            color = BrutalYellow.copy(alpha = 0.24f),
                            topLeft = Offset(bandLeft, 0f),
                            size = Size((groupWidth - 4.dp.toPx()).coerceAtLeast(0f), size.height),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }

                    if (chartType == TrendChartType.BAR) {
                        val barWidth = (groupWidth * 0.28f).coerceIn(8.dp.toPx(), 16.dp.toPx())
                        val barGap = 4.dp.toPx()
                        val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        val borderStroke = Stroke(width = 1.5.dp.toPx())

                        points.forEachIndexed { index, pt ->
                            val centerX = groupWidth * index + groupWidth / 2f
                            val incH = ((pt.income.toFloat() / maxValue) * plotHeight * progressAnim.value)
                                .coerceAtLeast(if (pt.income > 0L) 5.dp.toPx() else 0f)
                            val expH = ((pt.expense.toFloat() / maxValue) * plotHeight * progressAnim.value)
                                .coerceAtLeast(if (pt.expense > 0L) 5.dp.toPx() else 0f)

                            if (incH > 0f) {
                                val topLeft = Offset(centerX - barWidth - barGap / 2f, size.height - incH)
                                val barSize = Size(barWidth, incH)
                                drawRoundRect(BrutalMintFill, topLeft, barSize, corner)
                                drawRoundRect(BrutalInk, topLeft, barSize, corner, style = borderStroke)
                            }
                            if (expH > 0f) {
                                val topLeft = Offset(centerX + barGap / 2f, size.height - expH)
                                val barSize = Size(barWidth, expH)
                                drawRoundRect(CrimsonPrimary, topLeft, barSize, corner)
                                drawRoundRect(BrutalInk, topLeft, barSize, corner, style = borderStroke)
                            }
                        }
                    } else {
                        val xPositions = points.indices.map { i -> groupWidth * i + groupWidth / 2f }
                        val incomePoints = points.mapIndexed { i, pt ->
                            val y = size.height - ((pt.income.toFloat() / maxValue) * plotHeight * progressAnim.value)
                            Offset(xPositions[i], y)
                        }
                        val expensePoints = points.mapIndexed { i, pt ->
                            val y = size.height - ((pt.expense.toFloat() / maxValue) * plotHeight * progressAnim.value)
                            Offset(xPositions[i], y)
                        }

                        // Vertical crosshair on selected point
                        if (selectedIndex in xPositions.indices) {
                            drawLine(
                                color = BrutalInk.copy(alpha = 0.45f),
                                start = Offset(xPositions[selectedIndex], topPad),
                                end = Offset(xPositions[selectedIndex], size.height),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        }

                        drawSeriesLineWithDots(
                            coords = incomePoints,
                            lineColor = EmeraldIncome,
                            dotFillColor = BrutalMintFill,
                            selectedIndex = selectedIndex,
                            baseY = size.height
                        )
                        drawSeriesLineWithDots(
                            coords = expensePoints,
                            lineColor = CrimsonPrimary,
                            dotFillColor = CrimsonPrimary,
                            selectedIndex = selectedIndex,
                            baseY = size.height
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    points.forEachIndexed { index, pt ->
                        val isSelected = index == selectedIndex
                        val isCurrent = pt.monthKey == activeMonthKey
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pt.label,
                                style = MonoMicroStyle.copy(
                                    fontWeight = if (isSelected || isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                color = when {
                                    isSelected -> CrimsonPrimary
                                    isCurrent -> BrutalInk
                                    else -> MutedSilver
                                },
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dedicated 12-Month (January – December) Line Chart with hover/tap/drag crosshair tooltip
 * displaying Pemasukan, Pengeluaran, and Arus Kas Bersih (Surplus/Defisit).
 */
@Composable
fun FullYearMonthlyLineChart(
    points: List<MonthlyTrendPoint>,
    isHidden: Boolean,
    modifier: Modifier = Modifier
) {
    val progressAnim = remember(points) { Animatable(0f) }
    LaunchedEffect(points) {
        progressAnim.snapTo(0f)
        progressAnim.animateTo(1f, animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing))
    }

    var selectedIndex by remember(points) {
        val latestActive = points.indexOfLast { it.income > 0L || it.expense > 0L }
        mutableIntStateOf(if (latestActive >= 0) latestActive else 0)
    }
    var hasUserInteracted by remember(points) { mutableStateOf(false) }

    val maxValue = max(1L, points.maxOfOrNull { max(it.income, it.expense) } ?: 1L)
    val activePoint = points.getOrNull(selectedIndex)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (activePoint != null) {
            CashflowTooltipBanner(
                title = activePoint.fullLabel,
                income = activePoint.income,
                expense = activePoint.expense,
                isHidden = isHidden,
                hint = if (!hasUserInteracted) "Geser / ketuk titik bulan" else null
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompactWidth = maxWidth < 340.dp

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp),
                verticalAlignment = Alignment.Top
            ) {
                ChartYAxisColumn(
                    maxValue = maxValue,
                    isHidden = isHidden,
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight()
                        .padding(bottom = 24.dp)
                )

                Spacer(Modifier.width(6.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .pointerInput(points) {
                                detectTapGestures { offset ->
                                    if (points.size > 1 && size.width > 0) {
                                        val padX = 10.dp.toPx()
                                        val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                                        val ratio = ((offset.x - padX) / usableW).coerceIn(0f, 1f)
                                        selectedIndex = (ratio * (points.size - 1)).roundToInt()
                                        hasUserInteracted = true
                                    }
                                }
                            }
                            .pointerInput(points) {
                                detectHorizontalDragGestures { change, _ ->
                                    if (points.size > 1 && size.width > 0) {
                                        val padX = 10.dp.toPx()
                                        val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                                        val ratio = ((change.position.x - padX) / usableW).coerceIn(0f, 1f)
                                        selectedIndex = (ratio * (points.size - 1)).roundToInt()
                                        hasUserInteracted = true
                                    }
                                }
                            }
                            .pointerInput(points) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Main)
                                        if (event.type == PointerEventType.Move) {
                                            val pos = event.changes.firstOrNull()?.position
                                            if (pos != null && points.size > 1 && size.width > 0) {
                                                val padX = 10.dp.toPx()
                                                val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                                                val ratio = ((pos.x - padX) / usableW).coerceIn(0f, 1f)
                                                selectedIndex = (ratio * (points.size - 1)).roundToInt()
                                                hasUserInteracted = true
                                            }
                                        }
                                    }
                                }
                            }
                    ) {
                        val topPad = 10.dp.toPx()
                        val padX = 10.dp.toPx()
                        val plotHeight = (size.height - topPad).coerceAtLeast(1f)
                        val usableWidth = (size.width - padX * 2f).coerceAtLeast(1f)

                        drawHorizontalGridLines(topPad = topPad, plotHeight = plotHeight)

                        if (points.size < 2) return@Canvas

                        val stepX = usableWidth / (points.size - 1)
                        val xCoords = points.indices.map { idx -> padX + idx * stepX }

                        // Active month vertical indicator
                        if (selectedIndex in xCoords.indices) {
                            drawLine(
                                color = BrutalInk.copy(alpha = 0.5f),
                                start = Offset(xCoords[selectedIndex], topPad),
                                end = Offset(xCoords[selectedIndex], size.height),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        }

                        val incomeCoords = points.mapIndexed { i, pt ->
                            val y = size.height - ((pt.income.toFloat() / maxValue) * plotHeight * progressAnim.value)
                            Offset(xCoords[i], y)
                        }
                        val expenseCoords = points.mapIndexed { i, pt ->
                            val y = size.height - ((pt.expense.toFloat() / maxValue) * plotHeight * progressAnim.value)
                            Offset(xCoords[i], y)
                        }

                        drawSeriesLineWithDots(
                            coords = incomeCoords,
                            lineColor = EmeraldIncome,
                            dotFillColor = BrutalMintFill,
                            selectedIndex = selectedIndex,
                            baseY = size.height,
                            compactDots = true
                        )
                        drawSeriesLineWithDots(
                            coords = expenseCoords,
                            lineColor = CrimsonPrimary,
                            dotFillColor = CrimsonPrimary,
                            selectedIndex = selectedIndex,
                            baseY = size.height,
                            compactDots = true
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    // Non-overlapping X-axis labels across Jan..Des
                    Row(modifier = Modifier.fillMaxWidth()) {
                        points.forEachIndexed { index, pt ->
                            val isSelected = index == selectedIndex
                            val showLabel = if (isCompactWidth) {
                                index % 2 == 0 || index == points.lastIndex
                            } else {
                                true
                            }
                            val textLabel = if (isCompactWidth) {
                                pt.label
                            } else {
                                // Show concise 3-letter on alternating or 1-letter? 2-char/3-char fits cleanly when alternating
                                if (index % 2 == 0 || isSelected || index == points.lastIndex) pt.label else "·"
                            }
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                if (showLabel || isSelected) {
                                    Text(
                                        text = if (isSelected) pt.label else textLabel,
                                        style = MonoMicroStyle.copy(
                                            fontSize = 9.5.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                        ),
                                        color = if (isSelected) CrimsonPrimary else MutedSilver,
                                        maxLines = 1,
                                        softWrap = false,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Year-over-Year (YoY) grouped comparison chart showing Total Pemasukan vs Total Pengeluaran per year.
 */
@Composable
fun YearlyComparisonBarChart(
    years: List<YearlyComparisonPoint>,
    selectedYear: Int,
    isHidden: Boolean,
    onSelectYear: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val barAnim = remember(years) { Animatable(0f) }
    LaunchedEffect(years) {
        barAnim.snapTo(0f)
        barAnim.animateTo(1f, animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing))
    }

    val maxValue = max(1L, years.maxOfOrNull { max(it.totalIncome, it.totalExpense) } ?: 1L)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp),
        verticalAlignment = Alignment.Top
    ) {
        ChartYAxisColumn(
            maxValue = maxValue,
            isHidden = isHidden,
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight()
                .padding(bottom = 24.dp)
        )

        Spacer(Modifier.width(6.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(years) {
                        detectTapGestures { offset ->
                            if (years.isNotEmpty() && size.width > 0) {
                                val idx = ((offset.x / size.width) * years.size)
                                    .toInt()
                                    .coerceIn(0, years.lastIndex)
                                onSelectYear(years[idx].year)
                            }
                        }
                    }
            ) {
                val topPad = 8.dp.toPx()
                val plotHeight = (size.height - topPad).coerceAtLeast(1f)

                drawHorizontalGridLines(topPad = topPad, plotHeight = plotHeight)

                if (years.isEmpty()) return@Canvas
                val groupWidth = size.width / years.size
                val barWidth = (groupWidth * 0.28f).coerceIn(12.dp.toPx(), 24.dp.toPx())
                val barGap = 6.dp.toPx()
                val corner = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                val borderStroke = Stroke(width = 1.75.dp.toPx())

                years.forEachIndexed { index, pt ->
                    val centerX = groupWidth * index + groupWidth / 2f
                    val isSelected = pt.year == selectedYear

                    if (isSelected) {
                        drawRoundRect(
                            color = BrutalYellow.copy(alpha = 0.26f),
                            topLeft = Offset(groupWidth * index + 4.dp.toPx(), 0f),
                            size = Size((groupWidth - 8.dp.toPx()).coerceAtLeast(0f), size.height),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }

                    val incH = ((pt.totalIncome.toFloat() / maxValue) * plotHeight * barAnim.value)
                        .coerceAtLeast(if (pt.totalIncome > 0L) 6.dp.toPx() else 0f)
                    val expH = ((pt.totalExpense.toFloat() / maxValue) * plotHeight * barAnim.value)
                        .coerceAtLeast(if (pt.totalExpense > 0L) 6.dp.toPx() else 0f)

                    if (incH > 0f) {
                        val topLeft = Offset(centerX - barWidth - barGap / 2f, size.height - incH)
                        val barSize = Size(barWidth, incH)
                        drawRoundRect(BrutalMintFill, topLeft, barSize, corner)
                        drawRoundRect(BrutalInk, topLeft, barSize, corner, style = borderStroke)
                    }
                    if (expH > 0f) {
                        val topLeft = Offset(centerX + barGap / 2f, size.height - expH)
                        val barSize = Size(barWidth, expH)
                        drawRoundRect(CrimsonPrimary, topLeft, barSize, corner)
                        drawRoundRect(BrutalInk, topLeft, barSize, corner, style = borderStroke)
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                years.forEach { pt ->
                    val isSelected = pt.year == selectedYear
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pt.year.toString(),
                            style = MonoSmallStyle.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) CrimsonPrimary else BrutalInk,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CashflowTooltipBanner(
    title: String,
    income: Long,
    expense: Long,
    isHidden: Boolean,
    hint: String? = null
) {
    val net = income - expense
    val statusLabel = when {
        net > 0L -> "Surplus"
        net < 0L -> "Defisit"
        else -> "Imbang"
    }
    val statusBg = when {
        net > 0L -> BrutalMintFill
        net < 0L -> CrimsonPrimary
        else -> BrutalSand
    }
    val statusFg = if (net < 0L) BrutalWhite else BrutalInk
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BrutalSand.copy(alpha = 0.72f))
            .border(1.5.dp, BrutalInk, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hint != null) {
                        Text(
                            text = "• $hint",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusBg)
                        .border(1.25.dp, BrutalInk, RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusFg,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TooltipMetricCol(
                    label = "Pemasukan",
                    value = if (isHidden) "Rp •••" else CurrencyFormatter.formatCompactRupiah(income),
                    valueColor = EmeraldIncome,
                    modifier = Modifier.weight(1f)
                )
                TooltipMetricCol(
                    label = "Pengeluaran",
                    value = if (isHidden) "Rp •••" else CurrencyFormatter.formatCompactRupiah(expense),
                    valueColor = RoseExpense,
                    modifier = Modifier.weight(1f)
                )
                TooltipMetricCol(
                    label = "Arus Bersih",
                    value = when {
                        isHidden -> "Rp •••"
                        net > 0L -> "+${CurrencyFormatter.formatCompactRupiah(net)}"
                        else -> CurrencyFormatter.formatCompactRupiah(net)
                    },
                    valueColor = if (net >= 0L) BrutalInk else RoseExpense,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TooltipMetricCol(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChartYAxisColumn(
    maxValue: Long,
    isHidden: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = if (isHidden) "•••" else CurrencyFormatter.formatAxisCompact(maxValue),
            style = MonoMicroStyle,
            color = MutedSilver,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = if (isHidden) "••" else CurrencyFormatter.formatAxisCompact(maxValue / 2L),
            style = MonoMicroStyle,
            color = MutedSilver,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = "0",
            style = MonoMicroStyle,
            color = MutedSilver,
            maxLines = 1
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHorizontalGridLines(
    topPad: Float,
    plotHeight: Float
) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
    val yTop = topPad
    val yMid = topPad + plotHeight / 2f
    val yBottom = size.height

    drawLine(
        color = BrutalInk.copy(alpha = 0.16f),
        start = Offset(0f, yTop),
        end = Offset(size.width, yTop),
        strokeWidth = 1.dp.toPx(),
        pathEffect = dash
    )
    drawLine(
        color = BrutalInk.copy(alpha = 0.16f),
        start = Offset(0f, yMid),
        end = Offset(size.width, yMid),
        strokeWidth = 1.dp.toPx(),
        pathEffect = dash
    )
    drawLine(
        color = BrutalInk,
        start = Offset(0f, yBottom),
        end = Offset(size.width, yBottom),
        strokeWidth = 1.75.dp.toPx()
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSeriesLineWithDots(
    coords: List<Offset>,
    lineColor: Color,
    dotFillColor: Color,
    selectedIndex: Int,
    baseY: Float,
    compactDots: Boolean = false
) {
    if (coords.isEmpty()) return

    if (coords.size >= 2) {
        val fillPath = Path().apply {
            moveTo(coords.first().x, baseY)
            coords.forEach { pt -> lineTo(pt.x, pt.y) }
            lineTo(coords.last().x, baseY)
            close()
        }
        drawPath(path = fillPath, color = dotFillColor.copy(alpha = 0.14f))

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                lineTo(coords[i].x, coords[i].y)
            }
        }
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }

    val baseRadius = if (compactDots) 3.2.dp.toPx() else 4.dp.toPx()
    val activeRadius = if (compactDots) 5.5.dp.toPx() else 6.dp.toPx()

    coords.forEachIndexed { idx, pt ->
        val isActive = idx == selectedIndex
        val r = if (isActive) activeRadius else baseRadius
        drawCircle(color = dotFillColor, radius = r, center = pt)
        drawCircle(
            color = BrutalInk,
            radius = r,
            center = pt,
            style = Stroke(width = if (isActive) 2.dp.toPx() else 1.5.dp.toPx())
        )
    }
}
