package com.example.model

import java.util.Calendar
import java.util.Locale

enum class WeekDay(
    val calendarDay: Int,
    val shortName: String,
    val fullName: String,
) {
    FRIDAY(Calendar.FRIDAY, "Fri", "Friday"),
    SATURDAY(Calendar.SATURDAY, "Sat", "Saturday"),
    SUNDAY(Calendar.SUNDAY, "Sun", "Sunday"),
    MONDAY(Calendar.MONDAY, "Mon", "Monday"),
    TUESDAY(Calendar.TUESDAY, "Tue", "Tuesday"),
    WEDNESDAY(Calendar.WEDNESDAY, "Wed", "Wednesday"),
    THURSDAY(Calendar.THURSDAY, "Thu", "Thursday");

    companion object {
        fun fromCalendarDay(day: Int): WeekDay =
            entries.firstOrNull { it.calendarDay == day } ?: FRIDAY
    }
}

enum class ShiftType(val storageValue: String) {
    NONE(""),
    DAY("DAY"),
    NIGHT("NIGHT");

    companion object {
        fun fromStorage(value: String?): ShiftType = when (value?.uppercase(Locale.US)) {
            "DAY" -> DAY
            "NIGHT" -> NIGHT
            else -> NONE
        }
    }
}

enum class ThemeMode(val storageValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromStorage(value: String?): ThemeMode = when (value) {
            "light" -> LIGHT
            "dark" -> DARK
            else -> SYSTEM
        }
    }
}

data class YearMonthKey(
    val year: Int,
    val month: Int, // 1..12
) : Comparable<YearMonthKey> {

    val storageKey: String
        get() = String.format(Locale.US, "%04d-%02d", year, month)

    fun plusMonths(offset: Int): YearMonthKey {
        val total = year * 12 + (month - 1) + offset
        val newYear = Math.floorDiv(total, 12)
        val newMonth = Math.floorMod(total, 12) + 1
        return YearMonthKey(newYear, newMonth)
    }

    fun formatTitle(): String = "${MONTH_NAMES[month - 1]} $year"

    fun formatShortTitle(): String = "${MONTH_SHORT_NAMES[month - 1]} $year"

    override fun compareTo(other: YearMonthKey): Int {
        val y = year.compareTo(other.year)
        return if (y != 0) y else month.compareTo(other.month)
    }

    companion object {
        private val MONTH_NAMES = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December",
        )
        private val MONTH_SHORT_NAMES = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
        )

        fun parse(key: String): YearMonthKey? {
            val parts = key.split("-")
            if (parts.size != 2) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            if (m !in 1..12) return null
            return YearMonthKey(y, m)
        }

        fun current(): YearMonthKey {
            val cal = Calendar.getInstance()
            return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }
    }
}

data class AppDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val weekDay: WeekDay,
) : Comparable<AppDate> {

    val isoString: String
        get() = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    val monthKey: YearMonthKey
        get() = YearMonthKey(year, month)

    /** Display format required by user: e.g. "01 Fri" */
    val shortRowLabel: String
        get() = String.format(Locale.US, "%02d %s", day, weekDay.shortName)

    val compactDayLabel: String
        get() = String.format(Locale.US, "%02d", day)

    override fun compareTo(other: AppDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    companion object {
        fun today(): AppDate {
            val cal = Calendar.getInstance()
            return fromCalendar(cal)
        }

        fun fromCalendar(cal: Calendar): AppDate = AppDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            weekDay = WeekDay.fromCalendarDay(cal.get(Calendar.DAY_OF_WEEK)),
        )

        fun parseIso(iso: String): AppDate? {
            val parts = iso.split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12 || d !in 1..31) return null
            val cal = Calendar.getInstance().apply {
                clear()
                set(y, m - 1, d, 12, 0, 0)
            }
            return fromCalendar(cal)
        }
    }
}

data class WeekSegment(
    val weekIndex: Int, // 1-based within the month
    val weekKey: String,
    val startDate: AppDate,
    val endDate: AppDate,
    val days: List<AppDate>,
)

object DateUtils {

    fun daysInMonth(monthKey: YearMonthKey): List<AppDate> {
        val cal = Calendar.getInstance().apply {
            clear()
            set(monthKey.year, monthKey.month - 1, 1, 12, 0, 0)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDay).map { day ->
            cal.set(Calendar.DAY_OF_MONTH, day)
            AppDate.fromCalendar(cal)
        }
    }

    /**
     * Groups all dates of a month into weeks running Friday to Thursday.
     * Whenever a Friday is encountered (except as the very first day of the month),
     * a new week segment begins.
     */
    fun groupIntoFridayToThursdayWeeks(monthKey: YearMonthKey): List<WeekSegment> {
        val allDays = daysInMonth(monthKey)
        if (allDays.isEmpty()) return emptyList()

        val groups = mutableListOf<List<AppDate>>()
        var current = mutableListOf<AppDate>()
        for (date in allDays) {
            if (date.weekDay == WeekDay.FRIDAY && current.isNotEmpty()) {
                groups.add(current)
                current = mutableListOf()
            }
            current.add(date)
        }
        if (current.isNotEmpty()) {
            groups.add(current)
        }

        return groups.mapIndexed { idx, list ->
            val start = list.first()
            val end = list.last()
            WeekSegment(
                weekIndex = idx + 1,
                weekKey = "${monthKey.storageKey}_${start.isoString}",
                startDate = start,
                endDate = end,
                days = list,
            )
        }
    }

    fun formatDayRange(start: AppDate, end: AppDate): String {
        return if (start.day == end.day) {
            "${start.compactDayLabel} ${start.weekDay.shortName}"
        } else {
            "${start.compactDayLabel} ${start.weekDay.shortName} – ${end.compactDayLabel} ${end.weekDay.shortName}"
        }
    }
}
