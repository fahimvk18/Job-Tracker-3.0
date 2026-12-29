package com.example

import com.example.model.AppDate
import com.example.model.DateUtils
import com.example.model.DayCalculationInput
import com.example.model.SalaryCalculator
import com.example.model.WeekDay
import com.example.model.YearMonthKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SalaryCalculatorTest {

    @Test
    fun december2026_groupsFridayToThursdayCorrectly() {
        val month = YearMonthKey(2026, 12) // Dec 1, 2026 is Tuesday
        val weeks = DateUtils.groupIntoFridayToThursdayWeeks(month)

        assertEquals(5, weeks.size)
        // Week 1: Tue 01 – Thu 03
        assertEquals(listOf(1, 2, 3), weeks[0].days.map { it.day })
        assertEquals(WeekDay.TUESDAY, weeks[0].startDate.weekDay)
        assertEquals(WeekDay.THURSDAY, weeks[0].endDate.weekDay)

        // Week 2: Fri 04 – Thu 10
        assertEquals(7, weeks[1].days.size)
        assertEquals(WeekDay.FRIDAY, weeks[1].startDate.weekDay)
        assertEquals(WeekDay.THURSDAY, weeks[1].endDate.weekDay)

        // Last week ends on Dec 31
        assertEquals(31, weeks.last().endDate.day)
        assertEquals(31, weeks.sumOf { it.days.size })
    }

    @Test
    fun january2027_startsOnFriday_noPartialLeadingWeek() {
        val month = YearMonthKey(2027, 1) // Jan 1, 2027 is Friday
        val weeks = DateUtils.groupIntoFridayToThursdayWeeks(month)

        assertEquals(WeekDay.FRIDAY, weeks[0].startDate.weekDay)
        assertEquals(7, weeks[0].days.size)
        assertEquals(31, weeks.sumOf { it.days.size })
    }

    @Test
    fun absentRule_neverCountsBeforeFirstEntry_today_future_orHoliday() {
        val dec2026 = DateUtils.daysInMonth(YearMonthKey(2026, 12))
        val today = AppDate.parseIso("2026-12-12")!! // Saturday
        val firstRecorded = AppDate.parseIso("2026-12-08")!! // Tuesday

        val inputs = dec2026.map { date ->
            DayCalculationInput(
                date = date,
                isPresent = date.day == 8 || date.day == 10, // Tue 08 & Thu 10 present
                overtimeHours = if (date.day == 8) 2.5 else 0.0,
            )
        }

        // Between Dec 08 (first recorded) and Dec 11 (yesterday):
        // Tue 08 = Present
        // Wed 09 = Absent (past, not Friday)
        // Thu 10 = Present
        // Fri 11 = Weekly holiday (excluded!)
        // Sat 12 = Today (excluded!)
        // Dec 13..31 = Future (excluded!)
        // Dec 01..07 = Before first recorded entry (excluded!)
        val result = SalaryCalculator.calculate(
            days = inputs,
            weeklyHoliday = WeekDay.FRIDAY,
            monthlySalary = 25000.0,
            overtimeRate = 100.0,
            absentDeduction = 500.0,
            today = today,
            globalFirstRecordedDate = firstRecorded,
        )

        assertEquals(2, result.presentDays)
        assertEquals(1, result.absentDays)
        assertEquals(listOf("2026-12-09"), result.absentDates.map { it.isoString })
        assertEquals(2.5, result.totalOvertimeHours, 0.001)
        assertEquals(250.0, result.overtimePay, 0.001)
        assertEquals(500.0, result.totalDeduction, 0.001)
        // 25000 - (1 * 500) + (2.5 * 100) = 24750
        assertEquals(24750.0, result.totalSalary, 0.001)
    }

    @Test
    fun absentRule_zeroAbsentWhenNoRecordedEntries() {
        val days = DateUtils.daysInMonth(YearMonthKey(2026, 12)).map {
            DayCalculationInput(it, isPresent = false, overtimeHours = 0.0)
        }
        val result = SalaryCalculator.calculate(
            days = days,
            weeklyHoliday = WeekDay.FRIDAY,
            monthlySalary = 20000.0,
            overtimeRate = 120.0,
            absentDeduction = 400.0,
            today = AppDate.parseIso("2026-12-29")!!,
            globalFirstRecordedDate = null,
        )

        assertEquals(0, result.absentDays)
        assertEquals(20000.0, result.totalSalary, 0.001)
    }

    @Test
    fun sanitizeDecimalInput_allowsValidDecimalsOnly() {
        assertEquals("1.5", SalaryCalculator.sanitizeDecimalInput("1.5"))
        assertEquals("1.55", SalaryCalculator.sanitizeDecimalInput("1.555"))
        assertEquals("0.5", SalaryCalculator.sanitizeDecimalInput(".5"))
        assertEquals("12.3", SalaryCalculator.sanitizeDecimalInput("1a2.3b"))
        assertEquals("12.34", SalaryCalculator.sanitizeDecimalInput("12.3.4"))
    }

    @Test
    fun formatMoneyAndHours_formatsCleanly() {
        assertEquals("৳25,000", SalaryCalculator.formatMoney(25000.0))
        assertEquals("৳24,750.5", SalaryCalculator.formatMoney(24750.5))
        assertEquals("−৳500", SalaryCalculator.formatMoney(-500.0))
        assertEquals("2.5", SalaryCalculator.formatHours(2.5))
        assertEquals("3", SalaryCalculator.formatHours(3.0))
        assertTrue(SalaryCalculator.isEntryRecorded(isPresent = true, overtimeHours = null, note = ""))
    }
}
