package com.example.ui

import com.example.model.AppDate
import com.example.model.MonthlyCalculationResult
import com.example.model.ShiftType
import com.example.model.ThemeMode
import com.example.model.WeekDay
import com.example.model.YearMonthKey

sealed class AppScreen {
    data object Home : AppScreen()
    data object History : AppScreen()
    data class MonthDetail(val monthKey: YearMonthKey) : AppScreen()
}

data class MonthSettingsUi(
    val salaryText: String = "",
    val overtimeRateText: String = "",
    val absentDeductionText: String = "",
    val weeklyHoliday: WeekDay = WeekDay.FRIDAY,
    val hasStoredValues: Boolean = false,
)

data class DayRowUi(
    val date: AppDate,
    val isPresent: Boolean,
    val overtimeText: String,
    val overtimeValue: Double,
    val note: String,
    val isHoliday: Boolean,
    val isToday: Boolean,
    val isFuture: Boolean,
    val isAbsent: Boolean,
    val shift: ShiftType,
)

data class WeekGroupUi(
    val weekIndex: Int,
    val weekKey: String,
    val rangeLabel: String,
    val startDate: AppDate,
    val endDate: AppDate,
    val shift: ShiftType,
    val days: List<DayRowUi>,
    val presentCount: Int,
    val overtimeTotal: Double,
)

data class HistoryMonthItem(
    val monthKey: YearMonthKey,
    val calculation: MonthlyCalculationResult,
    val weeklyHoliday: WeekDay,
    val hasCustomSalary: Boolean,
    val hasCustomRate: Boolean,
    val weekShifts: List<WeekShiftSummary>,
    val recordedDays: List<DayRowUi>,
)

data class WeekShiftSummary(
    val weekIndex: Int,
    val rangeLabel: String,
    val shift: ShiftType,
    val presentCount: Int,
    val overtimeHours: Double,
)

data class ShiftPayUiState(
    val currentScreen: AppScreen = AppScreen.Home,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val activeMonth: YearMonthKey = YearMonthKey.current(),
    val today: AppDate = AppDate.today(),
    val settingsExpanded: Boolean = true,
    val settings: MonthSettingsUi = MonthSettingsUi(),
    val weekGroups: List<WeekGroupUi> = emptyList(),
    val summary: MonthlyCalculationResult = MonthlyCalculationResult(
        presentDays = 0,
        absentDays = 0,
        absentDates = emptyList(),
        totalOvertimeHours = 0.0,
        monthlySalary = 0.0,
        overtimeRate = 0.0,
        absentDeductionPerDay = 0.0,
        overtimePay = 0.0,
        totalDeduction = 0.0,
        totalSalary = 0.0,
    ),
    val historyItems: List<HistoryMonthItem> = emptyList(),
    val selectedDetail: HistoryMonthItem? = null,
    val isCurrentMonth: Boolean = true,
)
