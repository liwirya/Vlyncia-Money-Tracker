package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.components.BrutalTokens
import com.example.ui.components.brutalShadow
import com.example.ui.theme.BrutalCanvas
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseExpense
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper

@Composable
fun PdfExportConfigDialog(
    defaultMonthKey: String,
    defaultYear: Int,
    allTransactions: List<TransactionEntity>,
    isExporting: Boolean,
    onDismiss: () -> Unit,
    onConfirmExport: (ownerName: String, startMonthKey: String, endMonthKey: String, filteredTxs: List<TransactionEntity>) -> Unit
) {
    val (initYear, initMonth) = remember(defaultMonthKey) {
        DateTimeHelper.yearAndMonthFromKey(defaultMonthKey)
    }

    var ownerName by remember { mutableStateOf("") }
    var ownerError by remember { mutableStateOf<String?>(null) }

    var startMonth by remember { mutableIntStateOf(initMonth) }
    var startYear by remember { mutableIntStateOf(initYear) }
    var endMonth by remember { mutableIntStateOf(initMonth) }
    var endYear by remember { mutableIntStateOf(initYear) }

    val startMonthKey = DateTimeHelper.monthKeyOf(startYear, startMonth)
    val endMonthKey = DateTimeHelper.monthKeyOf(endYear, endMonth)
    val isRangeInvalid = endMonthKey < startMonthKey

    val matchingTransactions = remember(allTransactions, startMonthKey, endMonthKey, isRangeInvalid) {
        if (isRangeInvalid) {
            emptyList()
        } else {
            allTransactions.filter { it.monthKey >= startMonthKey && it.monthKey <= endMonthKey }
        }
    }

    val previewIncome = remember(matchingTransactions) {
        matchingTransactions.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amount }
    }
    val previewExpense = remember(matchingTransactions) {
        matchingTransactions.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amount }
    }
    val previewNet = previewIncome - previewExpense

    val dialogShape = RoundedCornerShape(18.dp)

    Dialog(
        onDismissRequest = { if (!isExporting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .brutalShadow(cornerRadius = 18.dp, shadowOffset = 4.dp)
                    .clip(dialogShape)
                    .background(BrutalWhite)
                    .background(BrutalCanvas)
                    .border(BrutalTokens.BorderCard, BrutalInk, dialogShape)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CrimsonPrimary)
                                .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = BrutalWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Export Laporan ke PDF",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrutalInk
                            )
                            Text(
                                text = "Atur nama pemilik & rentang periode",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(BrutalWhite)
                            .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(9.dp))
                            .clickable(enabled = !isExporting, onClick = onDismiss)
                            .testTag("pdf_dialog_close"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                            tint = BrutalInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = BrutalInk.copy(alpha = 0.2f), thickness = 1.5.dp)

                // 1. Nama Pemilik Laporan
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Nama Pemilik Laporan *",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrutalInk
                    )
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = {
                            ownerName = it
                            ownerError = null
                        },
                        placeholder = { Text("Valencia", color = MutedSilver) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = BrutalWhite,
                            unfocusedContainerColor = BrutalWhite,
                            focusedBorderColor = BrutalInk,
                            unfocusedBorderColor = BrutalInk,
                            focusedTextColor = BrutalInk,
                            unfocusedTextColor = BrutalInk,
                            cursorColor = CrimsonPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pdf_owner_name_input")
                    )
                    Text(
                        text = "Judul PDF: Rekapitulasi Keuangan - ${ownerName.trim().ifEmpty { "Valencia" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (ownerError != null) {
                        Text(
                            text = ownerError!!,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoseExpense
                        )
                    }
                }

                // 2. Preset Periode Cepat
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Preset Cepat Periode",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrutalInk
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isThisMonth = startMonthKey == defaultMonthKey && endMonthKey == defaultMonthKey
                        val isFullYear = startMonth == 1 && endMonth == 12 && startYear == defaultYear && endYear == defaultYear
                        val sixStartKey = DateTimeHelper.shiftMonthKey(defaultMonthKey, -5)
                        val isSixMonths = startMonthKey == sixStartKey && endMonthKey == defaultMonthKey

                        PresetChip(
                            label = "Bulan Ini",
                            selected = isThisMonth,
                            onClick = {
                                val (y, m) = DateTimeHelper.yearAndMonthFromKey(defaultMonthKey)
                                startYear = y; startMonth = m
                                endYear = y; endMonth = m
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pdf_preset_this_month")
                        )
                        PresetChip(
                            label = "6 Bulan",
                            selected = isSixMonths,
                            onClick = {
                                val (sy, sm) = DateTimeHelper.yearAndMonthFromKey(sixStartKey)
                                val (ey, em) = DateTimeHelper.yearAndMonthFromKey(defaultMonthKey)
                                startYear = sy; startMonth = sm
                                endYear = ey; endMonth = em
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pdf_preset_6_months")
                        )
                        PresetChip(
                            label = "1 Tahun Penuh",
                            selected = isFullYear,
                            onClick = {
                                startYear = defaultYear; startMonth = 1
                                endYear = defaultYear; endMonth = 12
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pdf_preset_full_year")
                        )
                    }
                }

                // 3. Pemilih Periode Kustom (Dari Bulan/Tahun – Sampai Bulan/Tahun)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih Rentang Periode Kustom",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrutalInk
                    )
                    PeriodRowSelector(
                        label = "Dari",
                        month = startMonth,
                        year = startYear,
                        onMonthSelected = { startMonth = it },
                        onYearChange = { startYear = it.coerceIn(2000, 2100) },
                        tagPrefix = "pdf_start"
                    )
                    PeriodRowSelector(
                        label = "Sampai",
                        month = endMonth,
                        year = endYear,
                        onMonthSelected = { endMonth = it },
                        onYearChange = { endYear = it.coerceIn(2000, 2100) },
                        tagPrefix = "pdf_end"
                    )
                }

                // 4. Live Status / Validation / Empty Warning Banner
                when {
                    isRangeInvalid -> {
                        WarningBanner(
                            title = "Rentang periode tidak valid",
                            message = "Periode akhir tidak boleh lebih awal dari periode awal.",
                            testTag = "pdf_invalid_range_warning"
                        )
                    }
                    matchingTransactions.isEmpty() -> {
                        WarningBanner(
                            title = "Belum ada transaksi di periode ini",
                            message = "Tidak ditemukan transaksi pada periode ${DateTimeHelper.formatMonthRange(startMonthKey, endMonthKey)}. Pilih rentang lain atau catat transaksi terlebih dahulu sebelum mengekspor PDF.",
                            testTag = "pdf_empty_transactions_warning"
                        )
                    }
                    else -> {
                        val previewShape = RoundedCornerShape(12.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(previewShape)
                                .background(BrutalWhite)
                                .border(BrutalTokens.BorderControl, BrutalInk, previewShape)
                                .padding(12.dp)
                                .testTag("pdf_ready_preview"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = DateTimeHelper.formatMonthRange(startMonthKey, endMonthKey),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrutalInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(BrutalMintFill)
                                        .border(1.25.dp, BrutalInk, RoundedCornerShape(7.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${matchingTransactions.size} transaksi",
                                        style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                        color = BrutalInk
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Pemasukan", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                                    Text(
                                        text = CurrencyFormatter.formatCompactRupiah(previewIncome),
                                        style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldIncome
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Pengeluaran", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                                    Text(
                                        text = CurrencyFormatter.formatCompactRupiah(previewExpense),
                                        style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                        color = RoseExpense
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Arus Kas", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                                    Text(
                                        text = CurrencyFormatter.formatCompactRupiah(previewNet),
                                        style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                        color = if (previewNet >= 0L) EmeraldIncome else RoseExpense
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val cancelShape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(cancelShape)
                            .background(BrutalWhite)
                            .border(BrutalTokens.BorderControl, BrutalInk, cancelShape)
                            .clickable(enabled = !isExporting, onClick = onDismiss)
                            .padding(vertical = 13.dp)
                            .testTag("pdf_dialog_cancel"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Batal",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrutalInk
                        )
                    }

                    val canExport = !isRangeInvalid && matchingTransactions.isNotEmpty() && !isExporting
                    val confirmShape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .weight(1.4f)
                            .then(
                                if (canExport) {
                                    Modifier.brutalShadow(cornerRadius = 12.dp, shadowOffset = 3.dp)
                                } else Modifier
                            )
                            .clip(confirmShape)
                            .background(if (canExport) CrimsonPrimary else BrutalSand)
                            .border(BrutalTokens.BorderControl, BrutalInk, confirmShape)
                            .clickable(enabled = canExport) {
                                val trimmedOwner = ownerName.trim()
                                if (trimmedOwner.isEmpty()) {
                                    ownerError = "Masukkan nama pemilik laporan terlebih dahulu"
                                } else {
                                    onConfirmExport(
                                        trimmedOwner,
                                        startMonthKey,
                                        endMonthKey,
                                        matchingTransactions
                                    )
                                }
                            }
                            .padding(vertical = 13.dp)
                            .testTag("pdf_dialog_confirm"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isExporting) "Menyiapkan PDF…" else "Simpan PDF",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (canExport) BrutalWhite else MutedSilver
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) BrutalYellow else BrutalWhite)
            .border(BrutalTokens.BorderControl, BrutalInk, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = BrutalInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PeriodRowSelector(
    label: String,
    month: Int,
    year: Int,
    onMonthSelected: (Int) -> Unit,
    onYearChange: (Int) -> Unit,
    tagPrefix: String
) {
    var monthMenuExpanded by remember { mutableStateOf(false) }
    val boxShape = RoundedCornerShape(10.dp)

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MutedSilver
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Month Dropdown Picker
            Box(modifier = Modifier.weight(1.25f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(boxShape)
                        .background(BrutalWhite)
                        .border(BrutalTokens.BorderControl, BrutalInk, boxShape)
                        .clickable { monthMenuExpanded = true }
                        .padding(horizontal = 12.dp)
                        .testTag("${tagPrefix}_month_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = DateTimeHelper.monthNameFull(month),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Pilih bulan",
                        tint = BrutalInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(
                    expanded = monthMenuExpanded,
                    onDismissRequest = { monthMenuExpanded = false },
                    modifier = Modifier.background(BrutalWhite)
                ) {
                    (1..12).forEach { m ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = DateTimeHelper.monthNameFull(m),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (m == month) FontWeight.ExtraBold else FontWeight.Medium
                                    ),
                                    color = BrutalInk
                                )
                            },
                            onClick = {
                                onMonthSelected(m)
                                monthMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Year Stepper
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(boxShape)
                    .background(BrutalSand)
                    .border(BrutalTokens.BorderControl, BrutalInk, boxShape),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { onYearChange(year - 1) }
                        .testTag("${tagPrefix}_year_prev"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Tahun sebelumnya",
                        tint = BrutalInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = year.toString(),
                    style = MonoBodyStyle.copy(fontWeight = FontWeight.ExtraBold),
                    color = BrutalInk,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { onYearChange(year + 1) }
                        .testTag("${tagPrefix}_year_next"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Tahun berikutnya",
                        tint = BrutalInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WarningBanner(
    title: String,
    message: String,
    testTag: String
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RoseContainer)
            .border(BrutalTokens.BorderControl, BrutalInk, shape)
            .padding(12.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = CrimsonPrimary,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(20.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = BrutalInk
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = BrutalInk
            )
        }
    }
}
