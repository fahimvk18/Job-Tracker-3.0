package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceRepository
import com.example.data.DailyEntryEntity
import com.example.data.MonthlySettingsEntity
import com.example.data.WeekShiftEntity
import com.example.model.AppDate
import com.example.model.DateUtils
import com.example.model.DayCalculationInput
import com.example.model.SalaryCalculator
import com.example.model.ShiftType
import com.example.model.ThemeMode
import com.example.model.WeekDay
import com.example.model.YearMonthKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class SettingsDraft(
    val salaryText: String? = null,
    val overtimeRateText: String? = null,
    val absentDeductionText: String? = null,
    val weeklyHoliday: WeekDay? = null,
)

private data class EntryDraft(
    val isPresent: Boolean? = null,
    val overtimeText: String? = null,
    val note: String? = null,
)

private data class DbSnapshot(
    val settingsMap: Map<String, MonthlySettingsEntity>,
    val weekShiftMap: Map<String, WeekShiftEntity>,
    val entriesMap: Map<String, DailyEntryEntity>,
    val themeMode: ThemeMode,
)

private data class UiMetaState(
    val screen: AppScreen = AppScreen.Home,
    val activeMonth: YearMonthKey = YearMonthKey.current(),
    val settingsExpanded: Boolean = true,
)

class ShiftPayViewModel(
    private val repository: AttendanceRepository,
    private val todayProvider: () -> AppDate = { AppDate.today() },
) : ViewModel() {

    private val metaState = MutableStateFlow(UiMetaState(activeMonth = todayProvider().monthKey))
    private val settingsDrafts = MutableStateFlow<Map<String, SettingsDraft>>(emptyMap())
    private val entryDrafts = MutableStateFlow<Map<String, EntryDraft>>(emptyMap())

    private var latestSettingsMap: Map<String, MonthlySettingsEntity> = emptyMap()
    private var latestEntriesMap: Map<String, DailyEntryEntity> = emptyMap()

    private val saveJobs = mutableMapOf<String, Job>()

    private val dbSnapshot = combine(
        repository.allMonthlySettings,
        repository.allWeekShifts,
        repository.allDailyEntries,
        repository.themeMode,
    ) { settings, shifts, entries, theme ->
        val sMap = settings.associateBy { it.monthKey }
        val wMap = shifts.associateBy { it.weekKey }
        val eMap = entries.associateBy { it.dateIso }
        latestSettingsMap = sMap
        latestEntriesMap = eMap
        DbSnapshot(
            settingsMap = sMap,
            weekShiftMap = wMap,
            entriesMap = eMap,
            themeMode = theme,
        )
    }

    val uiState: StateFlow<ShiftPayUiState> = combine(
        dbSnapshot,
        metaState,
        settingsDrafts,
        entryDrafts,
    ) { db, meta, sDrafts, eDrafts ->
        buildUiState(db, meta, sDrafts, eDrafts)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShiftPayUiState(
            activeMonth = todayProvider().monthKey,
            today = todayProvider(),
        ),
    )

    private fun buildUiState(
        db: DbSnapshot,
        meta: UiMetaState,
        sDrafts: Map<String, SettingsDraft>,
        eDrafts: Map<String, EntryDraft>,
    ): ShiftPayUiState {
        val today = todayProvider()
        val activeMonthKey = meta.activeMonth.storageKey

        // Determine global first recorded entry across DB + active live drafts
        val allDates = mutableSetOf<String>()
        allDates.addAll(db.entriesMap.keys)
        allDates.addAll(eDrafts.keys)

        val globalFirstRecordedDate = allDates
            .mapNotNull { iso ->
                val resolved = resolveEntry(iso, db.entriesMap[iso], eDrafts[iso])
                if (SalaryCalculator.isEntryRecorded(resolved.isPresent, resolved.overtimeValue, resolved.note)) {
                    AppDate.parseIso(iso)
                } else {
                    null
                }
            }
            .minOrNull()

        // Active Month Settings
        val activeSettings = resolveSettings(
            monthKey = activeMonthKey,
            stored = db.settingsMap[activeMonthKey],
            draft = sDrafts[activeMonthKey],
        )

        // Active Month Weeks & Rows
        val weeks = DateUtils.groupIntoFridayToThursdayWeeks(meta.activeMonth)
        val weekGroups = weeks.map { segment ->
            val shift = ShiftType.fromStorage(db.weekShiftMap[segment.weekKey]?.shift)
            val rowInputs = segment.days.map { date ->
                val entry = resolveEntry(date.isoString, db.entriesMap[date.isoString], eDrafts[date.isoString])
                DayCalculationInput(
                    date = date,
                    isPresent = entry.isPresent,
                    overtimeHours = entry.overtimeValue,
                )
            }
            val weekCalc = SalaryCalculator.calculate(
                days = rowInputs,
                weeklyHoliday = activeSettings.weeklyHoliday,
                monthlySalary = null,
                overtimeRate = null,
                absentDeduction = null,
                today = today,
                globalFirstRecordedDate = globalFirstRecordedDate,
            )
            val absentIsoSet = weekCalc.absentDates.map { it.isoString }.toSet()

            val dayRows = segment.days.map { date ->
                val entry = resolveEntry(date.isoString, db.entriesMap[date.isoString], eDrafts[date.isoString])
                DayRowUi(
                    date = date,
                    isPresent = entry.isPresent,
                    overtimeText = entry.overtimeText,
                    overtimeValue = entry.overtimeValue,
                    note = entry.note,
                    isHoliday = date.weekDay == activeSettings.weeklyHoliday,
                    isToday = date == today,
                    isFuture = date > today,
                    isAbsent = date.isoString in absentIsoSet,
                    shift = shift,
                )
            }
            WeekGroupUi(
                weekIndex = segment.weekIndex,
                weekKey = segment.weekKey,
                rangeLabel = DateUtils.formatDayRange(segment.startDate, segment.endDate),
                startDate = segment.startDate,
                endDate = segment.endDate,
                shift = shift,
                days = dayRows,
                presentCount = dayRows.count { it.isPresent },
                overtimeTotal = dayRows.sumOf { it.overtimeValue },
            )
        }

        val activeMonthInputs = weekGroups.flatMap { wg ->
            wg.days.map { d ->
                DayCalculationInput(
                    date = d.date,
                    isPresent = d.isPresent,
                    overtimeHours = d.overtimeValue,
                )
            }
        }
        val activeSummary = SalaryCalculator.calculate(
            days = activeMonthInputs,
            weeklyHoliday = activeSettings.weeklyHoliday,
            monthlySalary = SalaryCalculator.parsePositiveDecimalOrNull(activeSettings.salaryText),
            overtimeRate = SalaryCalculator.parsePositiveDecimalOrNull(activeSettings.overtimeRateText),
            absentDeduction = SalaryCalculator.parsePositiveDecimalOrNull(activeSettings.absentDeductionText),
            today = today,
            globalFirstRecordedDate = globalFirstRecordedDate,
        )

        // Build History items for every month with saved data
        val historyMonthKeys = buildSavedMonthKeys(db, sDrafts, eDrafts)
        val historyItems = historyMonthKeys
            .sortedDescending()
            .map { ym ->
                buildHistoryItem(
                    monthKey = ym,
                    db = db,
                    sDrafts = sDrafts,
                    eDrafts = eDrafts,
                    today = today,
                    globalFirstRecordedDate = globalFirstRecordedDate,
                )
            }

        val selectedDetail = when (val s = meta.screen) {
            is AppScreen.MonthDetail -> historyItems.firstOrNull { it.monthKey == s.monthKey }
                ?: buildHistoryItem(
                    monthKey = s.monthKey,
                    db = db,
                    sDrafts = sDrafts,
                    eDrafts = eDrafts,
                    today = today,
                    globalFirstRecordedDate = globalFirstRecordedDate,
                )
            else -> null
        }

        return ShiftPayUiState(
            currentScreen = meta.screen,
            themeMode = db.themeMode,
            activeMonth = meta.activeMonth,
            today = today,
            settingsExpanded = meta.settingsExpanded,
            settings = activeSettings,
            weekGroups = weekGroups,
            summary = activeSummary,
            historyItems = historyItems,
            selectedDetail = selectedDetail,
            isCurrentMonth = meta.activeMonth == today.monthKey,
        )
    }

    private fun buildSavedMonthKeys(
        db: DbSnapshot,
        sDrafts: Map<String, SettingsDraft>,
        eDrafts: Map<String, EntryDraft>,
    ): Set<YearMonthKey> {
        val keys = mutableSetOf<String>()

        db.settingsMap.forEach { (monthKey, entity) ->
            val hasNumbers = entity.monthlySalary != null ||
                entity.overtimeRate != null ||
                (entity.absentDeduction != null && entity.absentDeduction > 0.0)
            if (hasNumbers) keys.add(monthKey)
        }
        sDrafts.forEach { (monthKey, draft) ->
            val hasNumbers = !draft.salaryText.isNullOrBlank() ||
                !draft.overtimeRateText.isNullOrBlank() ||
                (SalaryCalculator.parsePositiveDecimalOrNull(draft.absentDeductionText.orEmpty()) ?: 0.0) > 0.0
            if (hasNumbers) keys.add(monthKey)
        }
        db.entriesMap.forEach { (dateIso, entity) ->
            if (SalaryCalculator.isEntryRecorded(entity.isPresent, entity.overtimeHours, entity.note)) {
                keys.add(entity.monthKey.ifBlank { dateIso.take(7) })
            }
        }
        eDrafts.forEach { (dateIso, draft) ->
            val resolved = resolveEntry(dateIso, db.entriesMap[dateIso], draft)
            if (SalaryCalculator.isEntryRecorded(resolved.isPresent, resolved.overtimeValue, resolved.note)) {
                keys.add(dateIso.take(7))
            }
        }
        db.weekShiftMap.values.forEach { shift ->
            if (ShiftType.fromStorage(shift.shift) != ShiftType.NONE) {
                keys.add(shift.monthKey)
            }
        }

        return keys.mapNotNull { YearMonthKey.parse(it) }.toSet()
    }

    private fun buildHistoryItem(
        monthKey: YearMonthKey,
        db: DbSnapshot,
        sDrafts: Map<String, SettingsDraft>,
        eDrafts: Map<String, EntryDraft>,
        today: AppDate,
        globalFirstRecordedDate: AppDate?,
    ): HistoryMonthItem {
        val mKey = monthKey.storageKey
        val settings = resolveSettings(mKey, db.settingsMap[mKey], sDrafts[mKey])
        val salaryVal = SalaryCalculator.parsePositiveDecimalOrNull(settings.salaryText)
        val rateVal = SalaryCalculator.parsePositiveDecimalOrNull(settings.overtimeRateText)
        val dedVal = SalaryCalculator.parsePositiveDecimalOrNull(settings.absentDeductionText)

        val weeks = DateUtils.groupIntoFridayToThursdayWeeks(monthKey)
        val allInputs = mutableListOf<DayCalculationInput>()
        val weekSummaries = mutableListOf<WeekShiftSummary>()
        val recordedDays = mutableListOf<DayRowUi>()

        for (segment in weeks) {
            val shift = ShiftType.fromStorage(db.weekShiftMap[segment.weekKey]?.shift)
            var weekPresent = 0
            var weekOt = 0.0
            for (date in segment.days) {
                val entry = resolveEntry(date.isoString, db.entriesMap[date.isoString], eDrafts[date.isoString])
                allInputs.add(
                    DayCalculationInput(
                        date = date,
                        isPresent = entry.isPresent,
                        overtimeHours = entry.overtimeValue,
                    ),
                )
                if (entry.isPresent) weekPresent++
                weekOt += entry.overtimeValue

                if (SalaryCalculator.isEntryRecorded(entry.isPresent, entry.overtimeValue, entry.note)) {
                    recordedDays.add(
                        DayRowUi(
                            date = date,
                            isPresent = entry.isPresent,
                            overtimeText = entry.overtimeText,
                            overtimeValue = entry.overtimeValue,
                            note = entry.note,
                            isHoliday = date.weekDay == settings.weeklyHoliday,
                            isToday = date == today,
                            isFuture = date > today,
                            isAbsent = false,
                            shift = shift,
                        ),
                    )
                }
            }
            weekSummaries.add(
                WeekShiftSummary(
                    weekIndex = segment.weekIndex,
                    rangeLabel = DateUtils.formatDayRange(segment.startDate, segment.endDate),
                    shift = shift,
                    presentCount = weekPresent,
                    overtimeHours = weekOt,
                ),
            )
        }

        val calc = SalaryCalculator.calculate(
            days = allInputs,
            weeklyHoliday = settings.weeklyHoliday,
            monthlySalary = salaryVal,
            overtimeRate = rateVal,
            absentDeduction = dedVal,
            today = today,
            globalFirstRecordedDate = globalFirstRecordedDate,
        )

        return HistoryMonthItem(
            monthKey = monthKey,
            calculation = calc,
            weeklyHoliday = settings.weeklyHoliday,
            hasCustomSalary = salaryVal != null,
            hasCustomRate = rateVal != null,
            weekShifts = weekSummaries,
            recordedDays = recordedDays,
        )
    }

    private fun resolveSettings(
        monthKey: String,
        stored: MonthlySettingsEntity?,
        draft: SettingsDraft?,
    ): MonthSettingsUi {
        val salaryText = draft?.salaryText ?: SalaryCalculator.formatNumberForInput(stored?.monthlySalary)
        val otRateText = draft?.overtimeRateText ?: SalaryCalculator.formatNumberForInput(stored?.overtimeRate)
        val deductionText = draft?.absentDeductionText ?: SalaryCalculator.formatNumberForInput(stored?.absentDeduction)
        val holiday = draft?.weeklyHoliday
            ?: stored?.let { WeekDay.fromCalendarDay(it.weeklyHolidayDayOfWeek) }
            ?: WeekDay.FRIDAY
        val hasStored = salaryText.isNotBlank() || otRateText.isNotBlank() || deductionText.isNotBlank()
        return MonthSettingsUi(
            salaryText = salaryText,
            overtimeRateText = otRateText,
            absentDeductionText = deductionText,
            weeklyHoliday = holiday,
            hasStoredValues = hasStored,
        )
    }

    private data class ResolvedEntry(
        val isPresent: Boolean,
        val overtimeText: String,
        val overtimeValue: Double,
        val note: String,
    )

    private fun resolveEntry(
        dateIso: String,
        stored: DailyEntryEntity?,
        draft: EntryDraft?,
    ): ResolvedEntry {
        val isPresent = draft?.isPresent ?: stored?.isPresent ?: false
        val otText = draft?.overtimeText ?: SalaryCalculator.formatNumberForInput(stored?.overtimeHours)
        val otValue = SalaryCalculator.parsePositiveDecimalOrNull(otText) ?: 0.0
        val note = draft?.note ?: stored?.note.orEmpty()
        return ResolvedEntry(
            isPresent = isPresent,
            overtimeText = otText,
            overtimeValue = otValue,
            note = note,
        )
    }

    // --- Navigation & UI actions ---

    fun changeMonth(offset: Int) {
        flushPendingWrites()
        metaState.update { it.copy(activeMonth = it.activeMonth.plusMonths(offset)) }
    }

    fun jumpToToday() {
        flushPendingWrites()
        metaState.update { it.copy(activeMonth = todayProvider().monthKey) }
    }

    fun openMonthInTracker(monthKey: YearMonthKey) {
        flushPendingWrites()
        metaState.update { it.copy(activeMonth = monthKey, screen = AppScreen.Home) }
    }

    fun navigateToHistory() {
        flushPendingWrites()
        metaState.update { it.copy(screen = AppScreen.History) }
    }

    fun navigateToMonthDetail(monthKey: YearMonthKey) {
        flushPendingWrites()
        metaState.update { it.copy(screen = AppScreen.MonthDetail(monthKey)) }
    }

    fun navigateBack() {
        metaState.update { current ->
            when (current.screen) {
                is AppScreen.MonthDetail -> current.copy(screen = AppScreen.History)
                is AppScreen.History -> current.copy(screen = AppScreen.Home)
                is AppScreen.Home -> current
            }
        }
    }

    fun toggleSettingsExpanded() {
        metaState.update { it.copy(settingsExpanded = !it.settingsExpanded) }
    }

    fun toggleDarkLightTheme(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        viewModelScope.launch {
            repository.saveThemeMode(next)
        }
    }

    // --- Settings Edits (scoped strictly to active month) ---

    fun updateSalary(raw: String) {
        val clean = SalaryCalculator.sanitizeDecimalInput(raw)
        val mKey = metaState.value.activeMonth.storageKey
        settingsDrafts.update { map ->
            val current = map[mKey] ?: SettingsDraft()
            map + (mKey to current.copy(salaryText = clean))
        }
        scheduleSettingsSave(mKey)
    }

    fun updateOvertimeRate(raw: String) {
        val clean = SalaryCalculator.sanitizeDecimalInput(raw)
        val mKey = metaState.value.activeMonth.storageKey
        settingsDrafts.update { map ->
            val current = map[mKey] ?: SettingsDraft()
            map + (mKey to current.copy(overtimeRateText = clean))
        }
        scheduleSettingsSave(mKey)
    }

    fun updateAbsentDeduction(raw: String) {
        val clean = SalaryCalculator.sanitizeDecimalInput(raw)
        val mKey = metaState.value.activeMonth.storageKey
        settingsDrafts.update { map ->
            val current = map[mKey] ?: SettingsDraft()
            map + (mKey to current.copy(absentDeductionText = clean))
        }
        scheduleSettingsSave(mKey)
    }

    fun updateWeeklyHoliday(weekDay: WeekDay) {
        val mKey = metaState.value.activeMonth.storageKey
        settingsDrafts.update { map ->
            val current = map[mKey] ?: SettingsDraft()
            map + (mKey to current.copy(weeklyHoliday = weekDay))
        }
        persistSettingsNow(mKey)
    }

    private fun scheduleSettingsSave(monthKey: String) {
        val jobKey = "settings_$monthKey"
        saveJobs[jobKey]?.cancel()
        saveJobs[jobKey] = viewModelScope.launch {
            delay(180L)
            persistSettingsNow(monthKey)
        }
    }

    private fun persistSettingsNow(monthKey: String) {
        val resolved = resolveSettings(monthKey, latestSettingsMap[monthKey], settingsDrafts.value[monthKey])
        viewModelScope.launch {
            repository.saveMonthlySettings(
                monthKey = monthKey,
                monthlySalary = SalaryCalculator.parsePositiveDecimalOrNull(resolved.salaryText),
                overtimeRate = SalaryCalculator.parsePositiveDecimalOrNull(resolved.overtimeRateText),
                absentDeduction = SalaryCalculator.parsePositiveDecimalOrNull(resolved.absentDeductionText),
                weeklyHoliday = resolved.weeklyHoliday,
            )
        }
    }

    // --- Weekly Shift Edit ---

    fun updateWeekShift(weekGroup: WeekGroupUi, shift: ShiftType) {
        val monthKey = weekGroup.startDate.monthKey.storageKey
        viewModelScope.launch {
            repository.saveWeekShift(
                weekKey = weekGroup.weekKey,
                monthKey = monthKey,
                weekStartDateIso = weekGroup.startDate.isoString,
                weekEndDateIso = weekGroup.endDate.isoString,
                weekIndex = weekGroup.weekIndex,
                shift = shift,
            )
        }
    }

    // --- Daily Entry Edits ---

    fun togglePresent(date: AppDate, isPresent: Boolean) {
        val iso = date.isoString
        entryDrafts.update { map ->
            val current = map[iso] ?: EntryDraft()
            map + (iso to current.copy(isPresent = isPresent))
        }
        persistEntryNow(iso, date.monthKey.storageKey)
    }

    fun updateOvertime(date: AppDate, raw: String) {
        val clean = SalaryCalculator.sanitizeDecimalInput(raw)
        val iso = date.isoString
        entryDrafts.update { map ->
            val current = map[iso] ?: EntryDraft()
            map + (iso to current.copy(overtimeText = clean))
        }
        scheduleEntrySave(iso, date.monthKey.storageKey)
    }

    fun updateNote(date: AppDate, note: String) {
        val limited = note.take(60)
        val iso = date.isoString
        entryDrafts.update { map ->
            val current = map[iso] ?: EntryDraft()
            map + (iso to current.copy(note = limited))
        }
        scheduleEntrySave(iso, date.monthKey.storageKey)
    }

    private fun scheduleEntrySave(dateIso: String, monthKey: String) {
        val jobKey = "entry_$dateIso"
        saveJobs[jobKey]?.cancel()
        saveJobs[jobKey] = viewModelScope.launch {
            delay(180L)
            persistEntryNow(dateIso, monthKey)
        }
    }

    private fun persistEntryNow(dateIso: String, monthKey: String) {
        val resolved = resolveEntry(dateIso, latestEntriesMap[dateIso], entryDrafts.value[dateIso])
        viewModelScope.launch {
            repository.saveDailyEntry(
                dateIso = dateIso,
                monthKey = monthKey,
                isPresent = resolved.isPresent,
                overtimeHours = SalaryCalculator.parsePositiveDecimalOrNull(resolved.overtimeText),
                note = resolved.note,
            )
        }
    }

    fun flushPendingWrites() {
        saveJobs.values.forEach { it.cancel() }
        saveJobs.clear()

        settingsDrafts.value.keys.toList().forEach { monthKey ->
            persistSettingsNow(monthKey)
        }
        entryDrafts.value.keys.toList().forEach { dateIso ->
            persistEntryNow(dateIso, dateIso.take(7))
        }
    }

    override fun onCleared() {
        flushPendingWrites()
        super.onCleared()
    }

    class Factory(private val repository: AttendanceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ShiftPayViewModel(repository) as T
        }
    }
}
