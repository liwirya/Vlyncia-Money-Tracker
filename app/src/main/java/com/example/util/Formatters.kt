package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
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
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(millis))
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

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", indonesianLocale)
        return sdf.format(Date(millis))
    }

    private fun parseMonthKey(monthKey: String): Pair<Int, Int> {
        val parts = monthKey.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val month = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12)
            ?: (Calendar.getInstance().get(Calendar.MONTH) + 1)
        return year to month
    }
}
