package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.AttendanceRepository
import com.example.model.ThemeMode
import com.example.ui.AppScreen
import com.example.ui.ShiftPayViewModel
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MonthDetailScreen
import com.example.ui.theme.ShiftPayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val repository = AttendanceRepository(db.shiftPayDao())

        setContent {
            val viewModel: ShiftPayViewModel = viewModel(
                factory = ShiftPayViewModel.Factory(repository),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(Unit) {
                onDispose {
                    viewModel.flushPendingWrites()
                }
            }

            ShiftPayTheme(darkTheme = isDarkTheme) {
                AnimatedContent(
                    targetState = uiState.currentScreen,
                    transitionSpec = {
                        val movingForward = when {
                            initialState is AppScreen.Home && targetState is AppScreen.History -> true
                            initialState is AppScreen.History && targetState is AppScreen.MonthDetail -> true
                            else -> false
                        }
                        if (movingForward) {
                            (slideInHorizontally(tween(220)) { it / 4 } + fadeIn(tween(180))) togetherWith
                                (slideOutHorizontally(tween(220)) { -it / 6 } + fadeOut(tween(160)))
                        } else {
                            (slideInHorizontally(tween(220)) { -it / 6 } + fadeIn(tween(180))) togetherWith
                                (slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(160)))
                        }
                    },
                    label = "screen_transition",
                ) { screen ->
                    when (screen) {
                        is AppScreen.Home -> HomeScreen(
                            uiState = uiState,
                            isDarkTheme = isDarkTheme,
                            onPreviousMonth = { viewModel.changeMonth(-1) },
                            onNextMonth = { viewModel.changeMonth(1) },
                            onJumpToToday = viewModel::jumpToToday,
                            onOpenHistory = viewModel::navigateToHistory,
                            onToggleTheme = { viewModel.toggleDarkLightTheme(isDarkTheme) },
                            onToggleSettingsExpanded = viewModel::toggleSettingsExpanded,
                            onSalaryChange = viewModel::updateSalary,
                            onOvertimeRateChange = viewModel::updateOvertimeRate,
                            onAbsentDeductionChange = viewModel::updateAbsentDeduction,
                            onWeeklyHolidayChange = viewModel::updateWeeklyHoliday,
                            onSelectShift = viewModel::updateWeekShift,
                            onTogglePresent = viewModel::togglePresent,
                            onOvertimeChange = viewModel::updateOvertime,
                            onNoteChange = viewModel::updateNote,
                        )
                        is AppScreen.History -> HistoryScreen(
                            historyItems = uiState.historyItems,
                            onBack = viewModel::navigateBack,
                            onSelectMonth = viewModel::navigateToMonthDetail,
                        )
                        is AppScreen.MonthDetail -> {
                            val detail = uiState.selectedDetail
                            if (detail != null) {
                                MonthDetailScreen(
                                    detail = detail,
                                    onBack = viewModel::navigateBack,
                                    onOpenInTracker = viewModel::openMonthInTracker,
                                )
                            } else {
                                HistoryScreen(
                                    historyItems = uiState.historyItems,
                                    onBack = viewModel::navigateBack,
                                    onSelectMonth = viewModel::navigateToMonthDetail,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
