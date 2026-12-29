package com.example.data

import com.example.model.SalaryCalculator
import com.example.model.ShiftType
import com.example.model.ThemeMode
import com.example.model.WeekDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AttendanceRepository(private val dao: ShiftPayDao) {

    val allMonthlySettings: Flow<List<MonthlySettingsEntity>> = dao.observeAllMonthlySettings()
    val allWeekShifts: Flow<List<WeekShiftEntity>> = dao.observeAllWeekShifts()
    val allDailyEntries: Flow<List<DailyEntryEntity>> = dao.observeAllDailyEntries()

    val themeMode: Flow<ThemeMode> = dao.observePreference(KEY_THEME_MODE)
        .map { ThemeMode.fromStorage(it) }

    suspend fun saveThemeMode(mode: ThemeMode) {
        dao.upsertPreference(AppPreferenceEntity(key = KEY_THEME_MODE, value = mode.storageValue))
    }

    suspend fun saveMonthlySettings(
        monthKey: String,
        monthlySalary: Double?,
        overtimeRate: Double?,
        absentDeduction: Double?,
        weeklyHoliday: WeekDay,
    ) {
        dao.upsertMonthlySettings(
            MonthlySettingsEntity(
                monthKey = monthKey,
                monthlySalary = monthlySalary,
                overtimeRate = overtimeRate,
                absentDeduction = absentDeduction,
                weeklyHolidayDayOfWeek = weeklyHoliday.calendarDay,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun saveWeekShift(
        weekKey: String,
        monthKey: String,
        weekStartDateIso: String,
        weekEndDateIso: String,
        weekIndex: Int,
        shift: ShiftType,
    ) {
        dao.upsertWeekShift(
            WeekShiftEntity(
                weekKey = weekKey,
                monthKey = monthKey,
                weekStartDateIso = weekStartDateIso,
                weekEndDateIso = weekEndDateIso,
                weekIndex = weekIndex,
                shift = shift.storageValue,
            ),
        )
    }

    suspend fun saveDailyEntry(
        dateIso: String,
        monthKey: String,
        isPresent: Boolean,
        overtimeHours: Double?,
        note: String,
    ) {
        val cleanNote = note.trim()
        val cleanOt = overtimeHours?.takeIf { it > 0.0 }
        if (!SalaryCalculator.isEntryRecorded(isPresent, cleanOt, cleanNote)) {
            dao.deleteDailyEntry(dateIso)
        } else {
            dao.upsertDailyEntry(
                DailyEntryEntity(
                    dateIso = dateIso,
                    monthKey = monthKey,
                    isPresent = isPresent,
                    overtimeHours = cleanOt,
                    note = note,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
