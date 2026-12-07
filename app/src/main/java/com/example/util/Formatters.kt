package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object CurrencyFormatter {
    private val idSymbols = DecimalFormatSymbols(Locale("in", "ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val intFormat = DecimalFormat("#,###", idSymbols)
    private val compactFormat = DecimalFormat("#,##0.#", idSymbols)

    fun formatRupiah(amount: Long, hidden: Boolean = false, showPlusSign: Boolean = false): String {
        if (hidden) return "Rp •••••••"
        val sign = when {
            amount < 0 -> "-"
            showPlusSign && amount > 0 -> "+"
            else -> ""
        }
        return "${sign}Rp ${intFormat.format(abs(amount))}"
    }

    fun formatCompactRupiah(amount: Long): String {
        val absAmount = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absAmount >= 1_000_000_000L -> "${sign}Rp ${compactFormat.format(absAmount / 1_000_000_000.0)} M"
            absAmount >= 1_000_000L -> "${sign}Rp ${compactFormat.format(absAmount / 1_000_000.0)} jt"
            absAmount >= 1_000L -> "${sign}Rp ${compactFormat.format(absAmount / 1_000.0)} rb"
            else -> "${sign}Rp $absAmount"
        }
    }

    fun formatAxisCompact(amount: Long): String {
        val absAmount = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absAmount == 0L -> "0"
            absAmount >= 1_000_000_000L -> "${sign}${compactFormat.format(absAmount / 1_000_000_000.0)}M"
            absAmount >= 1_000_000L -> "${sign}${compactFormat.format(absAmount / 1_000_000.0)}jt"
            absAmount >= 1_000L -> "${sign}${compactFormat.format(absAmount / 1_000.0)}rb"
            else -> "${sign}$absAmount"
        }
    }

    fun formatSignedPercent(value: Double): String {
        val sign = if (value > 0.0) "+" else if (value < 0.0) "-" else ""
        return "${sign}${compactFormat.format(abs(value))}%"
    }

    fun formatInputGrouping(rawDigits: String): String {
        val cleaned = rawDigits.filter { it.isDigit() }.trimStart('0')
        if (cleaned.isEmpty()) return ""
        val parsed = cleaned.take(14).toLongOrNull() ?: return cleaned
        return intFormat.format(parsed)
    }

    fun parseRupiahInput(input: String): Long {
        val digits = input.filter { it.isDigit() }
        return digits.toLongOrNull() ?: 0L
    }
}

object DateTimeHelper {
    private val indonesianLocale = Locale("in", "ID")
    private val monthNamesFull = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )
    private val monthNamesShort = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun currentMonthKey(): String = monthKeyFromMillis(System.currentTimeMillis())

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun yearFromMonthKey(monthKey: String): Int = parseMonthKey(monthKey).first

    fun yearAndMonthFromKey(monthKey: String): Pair<Int, Int> = parseMonthKey(monthKey)

    fun monthKeyOf(year: Int, month: Int): String =
        String.format(Locale.US, "%04d-%02d", year.coerceIn(2000, 2100), month.coerceIn(1, 12))

    fun monthNameFull(month: Int): String =
        monthNamesFull.getOrElse(month.coerceIn(1, 12) - 1) { "Januari" }

    fun monthNameShort(month: Int): String =
        monthNamesShort.getOrElse(month.coerceIn(1, 12) - 1) { "Jan" }

    fun formatMonthRange(startMonthKey: String, endMonthKey: String): String {
        return if (startMonthKey == endMonthKey) {
            formatMonthFull(startMonthKey)
        } else {
            "${formatMonthFull(startMonthKey)} – ${formatMonthFull(endMonthKey)}"
        }
    }

    fun monthKeysForYear(year: Int): List<String> =
        (1..12).map { month -> String.format(Locale.US, "%04d-%02d", year, month) }

    fun monthKeyFromMillis(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        return String.format(Locale.US, "%04d-%02d", year, month)
    }

    fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
        val (year, month) = parseMonthKey(monthKey)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return String.format(
            Locale.US,
            "%04d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1
        )
    }

    fun recentMonthKeysEndingAt(endMonthKey: String, count: Int = 6): List<String> {
        return (count - 1 downTo 0).map { offset ->
            shiftMonthKey(endMonthKey, -offset)
        }
    }

    fun formatMonthFull(monthKey: String): String {
        val (year, month) = parseMonthKey(monthKey)
        val name = monthNamesFull.getOrElse(month - 1) { "Januari" }
        return "$name $year"
    }

    fun formatMonthFullNameOnly(monthKey: String): String {
        val (_, month) = parseMonthKey(monthKey)
        return monthNamesFull.getOrElse(month - 1) { "Januari" }
    }

    fun formatMonthShort(monthKey: String): String {
        val (year, month) = parseMonthKey(monthKey)
        val name = monthNamesShort.getOrElse(month - 1) { "Jan" }
        return "$name $year"
    }

    fun formatMonthLabelOnly(monthKey: String): String {
        val (_, month) = parseMonthKey(monthKey)
        return monthNamesShort.getOrElse(month - 1) { "Jan" }
    }

    fun daysElapsedInMonth(monthKey: String): Int {
        val (year, month) = parseMonthKey(monthKey)
        val now = Calendar.getInstance()
        val nowYear = now.get(Calendar.YEAR)
        val nowMonth = now.get(Calendar.MONTH) + 1
        return if (year == nowYear && month == nowMonth) {
            now.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
        } else {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            cal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
        }
    }

    fun dayGroupKey(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /**
     * Converts a local epoch timestamp to UTC midnight millis representing the EXACT SAME
     * local calendar date (YYYY-MM-DD), as required by Material 3 DatePicker.
     */
    fun localMillisToUtcDatePickerMillis(localMillis: Long): Long {
        val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
        }
        return utcCal.timeInMillis
    }

    /**
     * Converts Material 3 DatePicker UTC midnight millis back into local timezone millis
     * on the EXACT same calendar date (YYYY-MM-DD), preserving local hour/minute so
     * negative/positive timezone offsets NEVER cause an off-by-one day shift.
     */
    fun utcDatePickerMillisToLocalMillis(utcPickerMillis: Long, referenceLocalMillis: Long): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcPickerMillis
        }
        val refCal = Calendar.getInstance().apply { timeInMillis = referenceLocalMillis }
        val localCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, refCal.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, refCal.get(Calendar.MINUTE))
            set(Calendar.SECOND, refCal.get(Calendar.SECOND))
            set(Calendar.MILLISECOND, 0)
        }
        return localCal.timeInMillis
    }

    fun formatDayHeader(millis: Long): String {
        val todayKey = dayGroupKey(System.currentTimeMillis())
        val yesterdayMillis = System.currentTimeMillis() - 86_400_000L
        val yesterdayKey = dayGroupKey(yesterdayMillis)
        val targetKey = dayGroupKey(millis)
        return when (targetKey) {
            todayKey -> "Hari Ini"
            yesterdayKey -> "Kemarin"
            else -> {
                val cal = Calendar.getInstance().apply { timeInMillis = millis }
                val day = cal.get(Calendar.DAY_OF_MONTH)
                val month = monthNamesShort.getOrElse(cal.get(Calendar.MONTH)) { "" }
                val year = cal.get(Calendar.YEAR)
                "$day $month $year"
            }
        }
    }

    fun formatFullDate(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = monthNamesFull.getOrElse(cal.get(Calendar.MONTH)) { "" }
        val year = cal.get(Calendar.YEAR)
        return "$day $month $year"
    }

    fun formatShortDate(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%02d/%02d/%04d",
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.YEAR)
        )
    }

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", indonesianLocale)
        return sdf.format(Date(millis))
    }

    fun effectiveDeductionDay(year: Int, month: Int, configuredDay: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return if (configuredDay >= 29) maxDay else configuredDay.coerceIn(1, maxDay)
    }

    fun localMillisForDate(year: Int, month: Int, day: Int, hour: Int = 9, minute: Int = 0): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, effectiveDeductionDay(year, month, day))
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun formatDeductionDayLabel(configuredDay: Int): String =
        if (configuredDay >= 29) "Akhir Bulan" else "Tanggal $configuredDay"

    fun nextAdminFeeScheduleText(
        autoDeductEnabled: Boolean,
        monthlyFee: Long,
        configuredDay: Int,
        lastDeductedPeriod: String
    ): String {
        if (monthlyFee <= 0L) return "Bebas Biaya Admin"
        if (!autoDeductEnabled) return "Potongan otomatis nonaktif"

        val now = Calendar.getInstance()
        val nowYear = now.get(Calendar.YEAR)
        val nowMonth = now.get(Calendar.MONTH) + 1
        val nowDay = now.get(Calendar.DAY_OF_MONTH)
        val currentPeriod = monthKeyOf(nowYear, nowMonth)

        return if (lastDeductedPeriod >= currentPeriod) {
            val nextMonthKey = shiftMonthKey(currentPeriod, 1)
            val (ny, nm) = parseMonthKey(nextMonthKey)
            val nextDay = effectiveDeductionDay(ny, nm, configuredDay)
            "Terpotong bulan ini • Berikutnya: $nextDay ${monthNameShort(nm)} $ny"
        } else {
            val thisMonthDay = effectiveDeductionDay(nowYear, nowMonth, configuredDay)
            if (nowDay > thisMonthDay) {
                "Siap dipotong bulan ini ($thisMonthDay ${monthNameShort(nowMonth)} $nowYear)"
            } else {
                "Akan dipotong: $thisMonthDay ${monthNameShort(nowMonth)} $nowYear"
            }
        }
    }

    fun formatAccountNumber(raw: String, hidden: Boolean = false): String {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return "Belum ada no. rekening"
        if (hidden) {
            val tail = digits.takeLast(4)
            return "•••• •••• $tail"
        }
        return digits.chunked(4).joinToString(" ")
    }

    private fun parseMonthKey(monthKey: String): Pair<Int, Int> {
        val parts = monthKey.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val month = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12)
            ?: (Calendar.getInstance().get(Calendar.MONTH) + 1)
        return year to month
    }
}
