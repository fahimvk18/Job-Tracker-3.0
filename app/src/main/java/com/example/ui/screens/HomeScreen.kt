package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AppDate
import com.example.model.ShiftType
import com.example.model.WeekDay
import com.example.ui.ShiftPayUiState
import com.example.ui.WeekGroupUi
import com.example.ui.components.DailyRowItem
import com.example.ui.components.MonthHeaderBar
import com.example.ui.components.SettingsCard
import com.example.ui.components.SummaryBottomBar
import com.example.ui.components.WeekHeaderItem

@Composable
fun HomeScreen(
    uiState: ShiftPayUiState,
    isDarkTheme: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onOpenHistory: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleSettingsExpanded: () -> Unit,
    onSalaryChange: (String) -> Unit,
    onOvertimeRateChange: (String) -> Unit,
    onAbsentDeductionChange: (String) -> Unit,
    onWeeklyHolidayChange: (WeekDay) -> Unit,
    onSelectShift: (WeekGroupUi, ShiftType) -> Unit,
    onTogglePresent: (AppDate, Boolean) -> Unit,
    onOvertimeChange: (AppDate, String) -> Unit,
    onNoteChange: (AppDate, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                shadowElevation = 2.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    MonthHeaderBar(
                        activeMonth = uiState.activeMonth,
                        isCurrentMonth = uiState.isCurrentMonth,
                        isDarkTheme = isDarkTheme,
                        historyCount = uiState.historyItems.size,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onJumpToToday = onJumpToToday,
                        onOpenHistory = onOpenHistory,
                        onToggleTheme = onToggleTheme,
                        modifier = Modifier.widthIn(max = 680.dp),
                    )
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,
            ) {
                SummaryBottomBar(
                    summary = uiState.summary,
                    modifier = Modifier.widthIn(max = 680.dp),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("daily_list"),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 12.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // 1. SETTINGS (top of home screen, editable, empty by default)
                item(key = "settings_card") {
                    SettingsCard(
                        settings = uiState.settings,
                        expanded = uiState.settingsExpanded,
                        onToggleExpanded = onToggleSettingsExpanded,
                        onSalaryChange = onSalaryChange,
                        onOvertimeRateChange = onOvertimeRateChange,
                        onAbsentDeductionChange = onAbsentDeductionChange,
                        onWeeklyHolidayChange = onWeeklyHolidayChange,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // 3. DAILY LIST grouped Friday to Thursday
                uiState.weekGroups.forEach { weekGroup ->
                    item(key = "week_header_${weekGroup.weekKey}") {
                        Spacer(modifier = Modifier.height(4.dp))
                        WeekHeaderItem(
                            weekGroup = weekGroup,
                            onSelectShift = { shift -> onSelectShift(weekGroup, shift) },
                        )
                    }

                    items(
                        items = weekGroup.days,
                        key = { it.date.isoString },
                    ) { dayRow ->
                        DailyRowItem(
                            row = dayRow,
                            onTogglePresent = { checked -> onTogglePresent(dayRow.date, checked) },
                            onOvertimeChange = { value -> onOvertimeChange(dayRow.date, value) },
                            onNoteChange = { text -> onNoteChange(dayRow.date, text) },
                        )
                    }
                }
            }
        }
    }
}
