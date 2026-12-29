package com.example.model

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

data class DayCalculationInput(
    val date: AppDate,
    val isPresent: Boolean,
    val overtimeHours: Double,
)

data class MonthlyCalculationResult(
    val presentDays: Int,
    val absentDays: Int,
    val absentDates: List<AppDate>,
    val totalOvertimeHours: Double,
    val monthlySalary: Double,
    val overtimeRate: Double,
    val absentDeductionPerDay: Double,
    val overtimePay: Double,
    val totalDeduction: Double,
    val totalSalary: Double,
)

object SalaryCalculator {

    /**
     * Calculates monthly attendance and payroll totals.
     *
     * Rules:
     * - Overtime pay = overtime hours × hourly rate
     * - Total = monthly salary − (absent days × deduction) + overtime pay
     * - Absent = unchecked past days (< today), excluding the weekly holiday,
     *   and never counting dates before globalFirstRecordedDate (or any days if null).
     */
    fun calculate(
        days: List<DayCalculationInput>,
        weeklyHoliday: WeekDay,
        monthlySalary: Double?,
        overtimeRate: Double?,
        absentDeduction: Double?,
        today: AppDate,
        globalFirstRecordedDate: AppDate?,
    ): MonthlyCalculationResult {
        val baseSalary = (monthlySalary ?: 0.0).coerceAtLeast(0.0)
        val rate = (overtimeRate ?: 0.0).coerceAtLeast(0.0)
        val deduction = (absentDeduction ?: 0.0).coerceAtLeast(0.0)

        var presentDays = 0
        var totalOt = 0.0
        val absentDates = mutableListOf<AppDate>()

        for (item in days) {
            if (item.isPresent) {
                presentDays += 1
            } else {
                val isPastDay = item.date < today
                val isHoliday = item.date.weekDay == weeklyHoliday
                val isOnOrAfterFirstEntry =
                    globalFirstRecordedDate != null && item.date >= globalFirstRecordedDate
                if (isPastDay && !isHoliday && isOnOrAfterFirstEntry) {
                    absentDates.add(item.date)
                }
            }
            if (item.overtimeHours > 0.0) {
                totalOt += item.overtimeHours
            }
        }

        val absentDays = absentDates.size
        val overtimePay = totalOt * rate
        val totalDeduction = absentDays * deduction
        val totalSalary = baseSalary - totalDeduction + overtimePay

        return MonthlyCalculationResult(
            presentDays = presentDays,
            absentDays = absentDays,
            absentDates = absentDates,
            totalOvertimeHours = totalOt,
            monthlySalary = baseSalary,
            overtimeRate = rate,
            absentDeductionPerDay = deduction,
            overtimePay = overtimePay,
            totalDeduction = totalDeduction,
            totalSalary = totalSalary,
        )
    }

    fun isEntryRecorded(isPresent: Boolean, overtimeHours: Double?, note: String): Boolean {
        return isPresent || (overtimeHours != null && overtimeHours > 0.0) || note.isNotBlank()
    }

    /** Accepts decimal digits and at most one dot, limiting to 2 decimal places. */
    fun sanitizeDecimalInput(raw: String, maxDecimals: Int = 2): String {
        val filtered = StringBuilder()
        var hasDot = false
        var decimals = 0
        for (ch in raw) {
            when {
                ch.isDigit() -> {
                    if (!hasDot) {
                        filtered.append(ch)
                    } else if (decimals < maxDecimals) {
                        filtered.append(ch)
                        decimals++
                    }
                }
                ch == '.' && !hasDot -> {
                    hasDot = true
                    if (filtered.isEmpty()) filtered.append('0')
                    filtered.append('.')
                }
            }
        }
        return filtered.toString()
    }

    fun parsePositiveDecimalOrNull(raw: String): Double? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed == ".") return null
        return trimmed.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
    }

    private val wholeFormat by lazy { DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US)) }
    private val decimalFormat by lazy { DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US)) }
    private val inputDecimalFormat by lazy { DecimalFormat("0.##", DecimalFormatSymbols(Locale.US)) }

    fun formatMoney(amount: Double, includeSymbol: Boolean = true): String {
        val isWhole = abs(amount - amount.toLong()) < 0.005
        val absText = if (isWhole) {
            wholeFormat.format(abs(amount))
        } else {
            decimalFormat.format(abs(amount))
        }
        val sign = if (amount < -0.005) "−" else ""
        return if (includeSymbol) "$sign৳$absText" else "$sign$absText"
    }

    fun formatHours(hours: Double): String {
        return decimalFormat.format(hours)
    }

    fun formatNumberForInput(value: Double?): String {
        if (value == null) return ""
        return inputDecimalFormat.format(value)
    }
}
