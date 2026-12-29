package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.WeekDay

@Entity(tableName = "monthly_settings")
data class MonthlySettingsEntity(
    @PrimaryKey val monthKey: String, // e.g. "2026-12"
    val monthlySalary: Double? = null,
    val overtimeRate: Double? = null,
    val absentDeduction: Double? = null,
    val weeklyHolidayDayOfWeek: Int = WeekDay.FRIDAY.calendarDay,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "week_shifts",
    indices = [Index(value = ["monthKey"])],
)
data class WeekShiftEntity(
    @PrimaryKey val weekKey: String, // e.g. "2026-12_2026-12-04"
    val monthKey: String,
    val weekStartDateIso: String,
    val weekEndDateIso: String,
    val weekIndex: Int,
    val shift: String = "", // "", "DAY", "NIGHT"
)

@Entity(
    tableName = "daily_entries",
    indices = [Index(value = ["monthKey"])],
)
data class DailyEntryEntity(
    @PrimaryKey val dateIso: String, // e.g. "2026-12-01"
    val monthKey: String,
    val isPresent: Boolean = false,
    val overtimeHours: Double? = null,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "app_preferences")
data class AppPreferenceEntity(
    @PrimaryKey val key: String,
    val value: String,
)
