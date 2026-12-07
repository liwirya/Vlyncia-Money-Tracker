package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.model.CategoryCatalog
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import java.io.IOException

data class PdfReportConfig(
    val ownerName: String,
    val startMonthKey: String,
    val endMonthKey: String,
    val transactions: List<TransactionEntity>,
    val walletsById: Map<Long, WalletEntity>
)

private data class PdfCategorySummaryRow(
    val categoryLabel: String,
    val typeLabel: String,
    val isIncome: Boolean,
    val count: Int,
    val percent: Int,
    val totalAmount: Long
)

object PdfReportGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2f)
    private const val FOOTER_Y = PAGE_HEIGHT - 28f
    private const val CONTENT_BOTTOM_LIMIT = PAGE_HEIGHT - 54f

    private val COLOR_INK = Color.rgb(18, 18, 18)
    private val COLOR_CRIMSON = Color.rgb(217, 22, 60)
    private val COLOR_EMERALD = Color.rgb(13, 143, 89)
    private val COLOR_AMBER = Color.rgb(196, 127, 0)
    private val COLOR_MUTED = Color.rgb(92, 92, 92)
    private val COLOR_SAND = Color.rgb(245, 241, 233)
    private val COLOR_YELLOW = Color.rgb(255, 226, 75)
    private val COLOR_MINT_BG = Color.rgb(227, 250, 238)
    private val COLOR_ROSE_BG = Color.rgb(255, 234, 239)
    private val COLOR_BORDER = Color.rgb(34, 34, 34)
    private val COLOR_LIGHT_LINE = Color.rgb(214, 209, 200)

    fun suggestedFileName(ownerName: String, startMonthKey: String, endMonthKey: String): String {
        val safeOwner = ownerName.trim()
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "Laporan" }
        val periodPart = if (startMonthKey == endMonthKey) {
            startMonthKey
        } else {
            "${startMonthKey}_sd_${endMonthKey}"
        }
        return "Rekapitulasi_Keuangan_${safeOwner}_${periodPart}.pdf"
    }

    fun writeToUri(context: Context, uri: Uri, config: PdfReportConfig): Result<Unit> {
        return runCatching {
            val document = buildPdfDocument(config)
            try {
                val outputStream = context.contentResolver.openOutputStream(uri)
                    ?: throw IOException("Tidak dapat membuka lokasi penyimpanan PDF")
                outputStream.use { stream ->
                    document.writeTo(stream)
                    stream.flush()
                }
            } finally {
                document.close()
            }
        }
    }

    private fun buildPdfDocument(config: PdfReportConfig): PdfDocument {
        val pdfDocument = PdfDocument()
        val sortedTxs = config.transactions.sortedBy { it.timestamp }
        val totalIncome = sortedTxs
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val totalExpense = sortedTxs.sumOf { tx ->
            when (tx.transactionType) {
                TransactionType.EXPENSE -> tx.amount
                TransactionType.TRANSFER -> tx.adminFee.coerceAtLeast(0L)
                TransactionType.INCOME -> 0L
            }
        }
        val netCashflow = totalIncome - totalExpense
        val periodText = DateTimeHelper.formatMonthRange(config.startMonthKey, config.endMonthKey)
        val printedDate = DateTimeHelper.formatFullDate(System.currentTimeMillis())
        val ownerTitle = config.ownerName.trim().ifEmpty { "Pengguna" }

        val categoryRows = buildCategorySummary(sortedTxs, totalIncome, totalExpense)

        var pageNumber = 0
        var currentPage: PdfDocument.Page? = null
        var canvas: Canvas? = null
        var cursorY = 0f

        fun startNewPage(isContinuation: Boolean) {
            currentPage?.let { page ->
                drawFooter(page.canvas, ownerTitle, pageNumber)
                pdfDocument.finishPage(page)
            }
            pageNumber += 1
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = pdfDocument.startPage(pageInfo)
            currentPage = page
            canvas = page.canvas

            // Pure white background
            val bgPaint = Paint().apply { color = Color.WHITE }
            page.canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

            // Top crimson accent strip
            val stripPaint = Paint().apply { color = COLOR_CRIMSON }
            page.canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 8f, stripPaint)

            if (!isContinuation) {
                cursorY = drawReportHeader(
                    canvas = page.canvas,
                    ownerName = ownerTitle,
                    periodText = periodText,
                    printedDate = printedDate
                )
            } else {
                cursorY = drawContinuationHeader(
                    canvas = page.canvas,
                    ownerName = ownerTitle,
                    periodText = periodText
                )
            }
        }

        fun ensureSpace(requiredHeight: Float, onNewPage: (() -> Unit)? = null) {
            if (cursorY + requiredHeight > CONTENT_BOTTOM_LIMIT) {
                startNewPage(isContinuation = true)
                onNewPage?.invoke()
            }
        }

        // Start Page 1
        startNewPage(isContinuation = false)

        // 1. Summary Cards (Total Pemasukan, Total Pengeluaran, Selisih / Arus Kas Bersih)
        cursorY = drawSummaryCards(
            canvas = canvas!!,
            startY = cursorY,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netCashflow = netCashflow
        )

        // 2. Category Breakdown Section
        if (categoryRows.isNotEmpty()) {
            ensureSpace(56f)
            cursorY = drawSectionTitle(canvas!!, cursorY, "RINGKASAN PER KATEGORI")
            cursorY = drawCategoryTableHeader(canvas!!, cursorY)

            categoryRows.forEachIndexed { index, row ->
                ensureSpace(22f) {
                    cursorY = drawSectionTitle(canvas!!, cursorY, "RINGKASAN PER KATEGORI (LANJUTAN)")
                    cursorY = drawCategoryTableHeader(canvas!!, cursorY)
                }
                cursorY = drawCategoryTableRow(
                    canvas = canvas!!,
                    y = cursorY,
                    row = row,
                    striped = index % 2 == 1
                )
            }
            cursorY += 16f
        }

        // 3. Full Transaction Table Section
        ensureSpace(64f)
        cursorY = drawSectionTitle(
            canvas!!,
            cursorY,
            "DAFTAR TRANSAKSI (${sortedTxs.size} TRANSAKSI)"
        )
        cursorY = drawTransactionTableHeader(canvas!!, cursorY)

        sortedTxs.forEachIndexed { index, tx ->
            ensureSpace(24f) {
                cursorY = drawSectionTitle(canvas!!, cursorY, "DAFTAR TRANSAKSI (LANJUTAN)")
                cursorY = drawTransactionTableHeader(canvas!!, cursorY)
            }
            cursorY = drawTransactionTableRow(
                canvas = canvas!!,
                y = cursorY,
                tx = tx,
                walletsById = config.walletsById,
                striped = index % 2 == 1
            )
        }

        // Closing Totals Strip
        ensureSpace(34f)
        cursorY += 6f
        drawTotalsClosingRow(
            canvas = canvas!!,
            y = cursorY,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netCashflow = netCashflow
        )

        // Finish last page
        currentPage?.let { page ->
            drawFooter(page.canvas, ownerTitle, pageNumber)
            pdfDocument.finishPage(page)
        }

        return pdfDocument
    }

    private fun buildCategorySummary(
        transactions: List<TransactionEntity>,
        totalIncome: Long,
        totalExpense: Long
    ): List<PdfCategorySummaryRow> {
        val expenseRows = transactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .groupBy { tx ->
                if (CategoryCatalog.isOtherCategory(tx.categoryKey) && tx.customCategoryName.isNotBlank()) {
                    "exp::${tx.customCategoryName.trim().lowercase()}"
                } else {
                    "exp::${tx.categoryKey}"
                }
            }
            .values
            .map { list ->
                val sum = list.sumOf { it.amount }
                val pct = if (totalExpense > 0L) ((sum.toDouble() / totalExpense.toDouble()) * 100.0).toInt() else 0
                PdfCategorySummaryRow(
                    categoryLabel = list.first().displayCategoryLabel(),
                    typeLabel = "Pengeluaran",
                    isIncome = false,
                    count = list.size,
                    percent = pct,
                    totalAmount = sum
                )
            }
            .sortedByDescending { it.totalAmount }

        val incomeRows = transactions
            .filter { it.transactionType == TransactionType.INCOME }
            .groupBy { tx ->
                if (CategoryCatalog.isOtherCategory(tx.categoryKey) && tx.customCategoryName.isNotBlank()) {
                    "inc::${tx.customCategoryName.trim().lowercase()}"
                } else {
                    "inc::${tx.categoryKey}"
                }
            }
            .values
            .map { list ->
                val sum = list.sumOf { it.amount }
                val pct = if (totalIncome > 0L) ((sum.toDouble() / totalIncome.toDouble()) * 100.0).toInt() else 0
                PdfCategorySummaryRow(
                    categoryLabel = list.first().displayCategoryLabel(),
                    typeLabel = "Pemasukan",
                    isIncome = true,
                    count = list.size,
                    percent = pct,
                    totalAmount = sum
                )
            }
            .sortedByDescending { it.totalAmount }

        return expenseRows + incomeRows
    }

    private fun drawReportHeader(
        canvas: Canvas,
        ownerName: String,
        periodText: String,
        printedDate: String
    ): Float {
        val kickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_CRIMSON
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val metaValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        var y = 32f
        canvas.drawText("VLYNCIA MONEY TRACKER", MARGIN_X, y, kickerPaint)

        y += 22f
        val fullTitle = ellipsize("Rekapitulasi Keuangan - $ownerName", titlePaint, CONTENT_WIDTH)
        canvas.drawText(fullTitle, MARGIN_X, y, titlePaint)

        y += 18f
        canvas.drawText("Periode:", MARGIN_X, y, metaLabelPaint)
        canvas.drawText(periodText, MARGIN_X + 46f, y, metaValuePaint)

        val dateLabel = "Tanggal Cetak: $printedDate"
        val dateWidth = metaLabelPaint.measureText(dateLabel)
        canvas.drawText(dateLabel, PAGE_WIDTH - MARGIN_X - dateWidth, y, metaLabelPaint)

        y += 12f
        val dividerPaint = Paint().apply {
            color = COLOR_INK
            strokeWidth = 2f
        }
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, dividerPaint)

        return y + 16f
    }

    private fun drawContinuationHeader(
        canvas: Canvas,
        ownerName: String,
        periodText: String
    ): Float {
        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val y = 28f
        canvas.drawText("Rekapitulasi Keuangan - $ownerName", MARGIN_X, y, leftPaint)
        val periodWidth = rightPaint.measureText(periodText)
        canvas.drawText(periodText, PAGE_WIDTH - MARGIN_X - periodWidth, y, rightPaint)

        val linePaint = Paint().apply {
            color = COLOR_BORDER
            strokeWidth = 1.2f
        }
        canvas.drawLine(MARGIN_X, y + 8f, PAGE_WIDTH - MARGIN_X, y + 8f, linePaint)
        return y + 22f
    }

    private fun drawSummaryCards(
        canvas: Canvas,
        startY: Float,
        totalIncome: Long,
        totalExpense: Long,
        netCashflow: Long
    ): Float {
        val gap = 10f
        val cardWidth = (CONTENT_WIDTH - gap * 2f) / 3f
        val cardHeight = 58f

        val cards = listOf(
            Triple(
                "TOTAL PEMASUKAN",
                CurrencyFormatter.formatRupiah(totalIncome),
                Pair(COLOR_MINT_BG, COLOR_EMERALD)
            ),
            Triple(
                "TOTAL PENGELUARAN",
                CurrencyFormatter.formatRupiah(totalExpense),
                Pair(COLOR_ROSE_BG, COLOR_CRIMSON)
            ),
            Triple(
                "SELISIH / ARUS KAS",
                CurrencyFormatter.formatRupiah(netCashflow, showPlusSign = true),
                Pair(COLOR_SAND, if (netCashflow >= 0L) COLOR_EMERALD else COLOR_CRIMSON)
            )
        )

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.04f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 12.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        cards.forEachIndexed { idx, (label, value, colors) ->
            val left = MARGIN_X + idx * (cardWidth + gap)
            val rect = RectF(left, startY, left + cardWidth, startY + cardHeight)

            // Crisp brutal offset shadow
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_INK }
            canvas.drawRoundRect(
                RectF(left + 2.5f, startY + 2.5f, left + cardWidth + 2.5f, startY + cardHeight + 2.5f),
                6f,
                6f,
                shadowPaint
            )

            fillPaint.color = colors.first
            canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
            canvas.drawRoundRect(rect, 6f, 6f, borderPaint)

            canvas.drawText(label, left + 10f, startY + 19f, labelPaint)

            valuePaint.color = colors.second
            val fittedValue = ellipsize(value, valuePaint, cardWidth - 20f)
            canvas.drawText(fittedValue, left + 10f, startY + 42f, valuePaint)
        }

        return startY + cardHeight + 20f
    }

    private fun drawSectionTitle(canvas: Canvas, y: Float, title: String): Float {
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_YELLOW }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.05f
        }
        val rect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 20f)
        canvas.drawRect(rect, badgePaint)
        canvas.drawRect(rect, borderPaint)
        canvas.drawText(title, MARGIN_X + 8f, y + 13.5f, textPaint)
        return y + 24f
    }

    private fun drawCategoryTableHeader(canvas: Canvas, y: Float): Float {
        val rowHeight = 20f
        val bgPaint = Paint().apply { color = COLOR_INK }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowHeight, bgPaint)

        val colCatX = MARGIN_X + 8f
        val colTypeX = MARGIN_X + 215f
        val colCountX = MARGIN_X + 315f
        val colPctX = MARGIN_X + 375f
        val colTotalRightX = MARGIN_X + CONTENT_WIDTH - 8f

        val textY = y + 13.5f
        canvas.drawText("Kategori", colCatX, textY, textPaint)
        canvas.drawText("Jenis", colTypeX, textY, textPaint)
        canvas.drawText("Jml", colCountX, textY, textPaint)
        canvas.drawText("Porsi", colPctX, textY, textPaint)
        val totalHeader = "Total Nominal"
        canvas.drawText(totalHeader, colTotalRightX - textPaint.measureText(totalHeader), textY, textPaint)

        return y + rowHeight
    }

    private fun drawCategoryTableRow(
        canvas: Canvas,
        y: Float,
        row: PdfCategorySummaryRow,
        striped: Boolean
    ): Float {
        val rowHeight = 20f
        if (striped) {
            val stripePaint = Paint().apply { color = COLOR_SAND }
            canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowHeight, stripePaint)
        }
        val linePaint = Paint().apply {
            color = COLOR_LIGHT_LINE
            strokeWidth = 0.75f
        }
        canvas.drawLine(MARGIN_X, y + rowHeight, MARGIN_X + CONTENT_WIDTH, y + rowHeight, linePaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (row.isIncome) COLOR_EMERALD else COLOR_CRIMSON
            textSize = 8.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        val colCatX = MARGIN_X + 8f
        val colTypeX = MARGIN_X + 215f
        val colCountX = MARGIN_X + 315f
        val colPctX = MARGIN_X + 375f
        val colTotalRightX = MARGIN_X + CONTENT_WIDTH - 8f
        val textY = y + 13.5f

        canvas.drawText(ellipsize(row.categoryLabel, textPaint, 200f), colCatX, textY, textPaint)
        canvas.drawText(row.typeLabel, colTypeX, textY, textPaint)
        canvas.drawText("${row.count}x", colCountX, textY, textPaint)
        canvas.drawText("${row.percent}%", colPctX, textY, textPaint)

        val amountStr = CurrencyFormatter.formatRupiah(row.totalAmount)
        canvas.drawText(amountStr, colTotalRightX - boldPaint.measureText(amountStr), textY, boldPaint)

        return y + rowHeight
    }

    private fun drawTransactionTableHeader(canvas: Canvas, y: Float): Float {
        val rowHeight = 21f
        val bgPaint = Paint().apply { color = COLOR_INK }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowHeight, bgPaint)

        val colDateX = MARGIN_X + 6f
        val colCatX = MARGIN_X + 66f
        val colWalletX = MARGIN_X + 172f
        val colNoteX = MARGIN_X + 286f
        val colTypeX = MARGIN_X + 388f
        val colAmountRightX = MARGIN_X + CONTENT_WIDTH - 6f

        val textY = y + 14f
        canvas.drawText("Tanggal", colDateX, textY, textPaint)
        canvas.drawText("Kategori", colCatX, textY, textPaint)
        canvas.drawText("Dompet / Tujuan", colWalletX, textY, textPaint)
        canvas.drawText("Catatan", colNoteX, textY, textPaint)
        canvas.drawText("Tipe", colTypeX, textY, textPaint)
        val amtHeader = "Nominal"
        canvas.drawText(amtHeader, colAmountRightX - textPaint.measureText(amtHeader), textY, textPaint)

        return y + rowHeight
    }

    private fun drawTransactionTableRow(
        canvas: Canvas,
        y: Float,
        tx: TransactionEntity,
        walletsById: Map<Long, WalletEntity>,
        striped: Boolean
    ): Float {
        val rowHeight = 21f
        if (striped) {
            val stripePaint = Paint().apply { color = COLOR_SAND }
            canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowHeight, stripePaint)
        }
        val linePaint = Paint().apply {
            color = COLOR_LIGHT_LINE
            strokeWidth = 0.75f
        }
        canvas.drawLine(MARGIN_X, y + rowHeight, MARGIN_X + CONTENT_WIDTH, y + rowHeight, linePaint)

        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val amountColor = when (tx.transactionType) {
            TransactionType.INCOME -> COLOR_EMERALD
            TransactionType.EXPENSE -> COLOR_CRIMSON
            TransactionType.TRANSFER -> COLOR_AMBER
        }
        val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = amountColor
            textSize = 8f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        val colDateX = MARGIN_X + 6f
        val colCatX = MARGIN_X + 66f
        val colWalletX = MARGIN_X + 172f
        val colNoteX = MARGIN_X + 286f
        val colTypeX = MARGIN_X + 388f
        val colAmountRightX = MARGIN_X + CONTENT_WIDTH - 6f

        val textY = y + 14f

        val dateStr = DateTimeHelper.formatShortDate(tx.timestamp)
        val categoryStr = tx.displayCategoryLabel()
        val sourceWalletName = walletsById[tx.walletId]?.name ?: "Dompet"
        val walletDetail = if (tx.transactionType == TransactionType.TRANSFER) {
            when {
                tx.recipientName.isNotBlank() -> "$sourceWalletName -> ${tx.recipientName}"
                tx.destinationWalletId != null -> {
                    val dest = walletsById[tx.destinationWalletId]?.name ?: "Tujuan"
                    "$sourceWalletName -> $dest"
                }
                else -> sourceWalletName
            }
        } else {
            sourceWalletName
        }
        val noteStr = tx.note.ifBlank { "—" }
        val typeShort = when (tx.transactionType) {
            TransactionType.INCOME -> "Masuk"
            TransactionType.EXPENSE -> "Keluar"
            TransactionType.TRANSFER -> "Transfer"
        }
        val amountStr = when (tx.transactionType) {
            TransactionType.INCOME -> "+${CurrencyFormatter.formatRupiah(tx.amount)}"
            TransactionType.EXPENSE -> "-${CurrencyFormatter.formatRupiah(tx.amount)}"
            TransactionType.TRANSFER -> CurrencyFormatter.formatRupiah(tx.amount)
        }

        canvas.drawText(dateStr, colDateX, textY, cellPaint)
        canvas.drawText(ellipsize(categoryStr, cellPaint, 100f), colCatX, textY, cellPaint)
        canvas.drawText(ellipsize(walletDetail, cellPaint, 108f), colWalletX, textY, cellPaint)
        canvas.drawText(ellipsize(noteStr, mutedPaint, 96f), colNoteX, textY, mutedPaint)
        canvas.drawText(typeShort, colTypeX, textY, cellPaint)
        canvas.drawText(
            ellipsize(amountStr, amountPaint, 92f),
            colAmountRightX - amountPaint.measureText(ellipsize(amountStr, amountPaint, 92f)),
            textY,
            amountPaint
        )

        return y + rowHeight
    }

    private fun drawTotalsClosingRow(
        canvas: Canvas,
        y: Float,
        totalIncome: Long,
        totalExpense: Long,
        netCashflow: Long
    ) {
        val rect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 26f)
        val bgPaint = Paint().apply { color = COLOR_SAND }
        val borderPaint = Paint().apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1.25f
        }
        canvas.drawRect(rect, bgPaint)
        canvas.drawRect(rect, borderPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val netPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (netCashflow >= 0L) COLOR_EMERALD else COLOR_CRIMSON
            textSize = 9f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        val summaryText =
            "Masuk: ${CurrencyFormatter.formatRupiah(totalIncome)}   |   Keluar: ${CurrencyFormatter.formatRupiah(totalExpense)}"
        canvas.drawText(summaryText, MARGIN_X + 8f, y + 16.5f, textPaint)

        val netLabel = "Selisih: ${CurrencyFormatter.formatRupiah(netCashflow, showPlusSign = true)}"
        canvas.drawText(
            netLabel,
            MARGIN_X + CONTENT_WIDTH - 8f - netPaint.measureText(netLabel),
            y + 16.5f,
            netPaint
        )
    }

    private fun drawFooter(canvas: Canvas, ownerName: String, pageNumber: Int) {
        val linePaint = Paint().apply {
            color = COLOR_LIGHT_LINE
            strokeWidth = 1f
        }
        canvas.drawLine(MARGIN_X, FOOTER_Y - 12f, PAGE_WIDTH - MARGIN_X, FOOTER_Y - 12f, linePaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("Vlyncia Money Tracker • Laporan Keuangan $ownerName", MARGIN_X, FOOTER_Y, footerPaint)
        val pageLabel = "Halaman $pageNumber"
        canvas.drawText(
            pageLabel,
            PAGE_WIDTH - MARGIN_X - footerPaint.measureText(pageLabel),
            FOOTER_Y,
            footerPaint
        )
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        val ellipsis = "…"
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + ellipsis) > maxWidth) {
            end -= 1
        }
        return text.substring(0, end) + ellipsis
    }
}
