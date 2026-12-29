package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SalaryCalculator
import com.example.model.ShiftType
import com.example.model.YearMonthKey
import com.example.ui.DayRowUi
import com.example.ui.HistoryMonthItem
import com.example.ui.WeekShiftSummary
import com.example.ui.theme.ShiftPayThemeDefaults
import com.example.ui.theme.TabularNumberStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthDetailScreen(
    detail: HistoryMonthItem,
    onBack: () -> Unit,
    onOpenInTracker: (YearMonthKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val ext = ShiftPayThemeDefaults.colors
    val calc = detail.calculation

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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("detail_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = detail.monthKey.formatTitle(),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Button(
                            onClick = { onOpenInTracker(detail.monthKey) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .testTag("open_in_tracker_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditCalendar,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_open_in_tracker),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("month_detail_list"),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Hero Total Salary Card
                item(key = "hero_summary") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = ext.summaryBarBg,
                        contentColor = ext.summaryBarFg,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.summary_total_salary).uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.8.sp),
                                color = ext.summaryBarMuted,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = SalaryCalculator.formatMoney(calc.totalSalary),
                                style = MaterialTheme.typography.displaySmall.merge(TabularNumberStyle).copy(
                                    fontSize = 34.sp,
                                ),
                                color = ext.summaryBarFg,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = ext.summaryBarFg.copy(alpha = 0.16f))
                            Spacer(modifier = Modifier.height(12.dp))

                            BreakdownLine(
                                label = stringResource(R.string.summary_base_salary),
                                value = SalaryCalculator.formatMoney(calc.monthlySalary),
                                labelColor = ext.summaryBarMuted,
                                valueColor = ext.summaryBarFg,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            BreakdownLine(
                                label = "${stringResource(R.string.summary_deduction)} (${calc.absentDays}d × ${SalaryCalculator.formatMoney(calc.absentDeductionPerDay)})",
                                value = if (calc.totalDeduction > 0.0) {
                                    "−${SalaryCalculator.formatMoney(calc.totalDeduction)}"
                                } else {
                                    SalaryCalculator.formatMoney(0.0)
                                },
                                labelColor = ext.summaryBarMuted,
                                valueColor = if (calc.totalDeduction > 0.0) Color(0xFFFFB4AB) else ext.summaryBarFg,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            BreakdownLine(
                                label = "${stringResource(R.string.summary_ot_pay)} (${SalaryCalculator.formatHours(calc.totalOvertimeHours)}h × ${SalaryCalculator.formatMoney(calc.overtimeRate)})",
                                value = if (calc.overtimePay > 0.0) {
                                    "+${SalaryCalculator.formatMoney(calc.overtimePay)}"
                                } else {
                                    SalaryCalculator.formatMoney(0.0)
                                },
                                labelColor = ext.summaryBarMuted,
                                valueColor = if (calc.overtimePay > 0.0) Color(0xFFFCD34D) else ext.summaryBarFg,
                            )
                        }
                    }
                }

                // Rates snapshot card
                item(key = "rates_snapshot") {
                    DetailSectionCard(title = stringResource(R.string.detail_rates_title)) {
                        BreakdownLine(
                            label = stringResource(R.string.label_monthly_salary),
                            value = if (detail.hasCustomSalary) {
                                SalaryCalculator.formatMoney(calc.monthlySalary)
                            } else {
                                stringResource(R.string.placeholder_empty)
                            },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BreakdownLine(
                            label = stringResource(R.string.label_overtime_rate),
                            value = if (detail.hasCustomRate) {
                                "${SalaryCalculator.formatMoney(calc.overtimeRate)} / hr"
                            } else {
                                stringResource(R.string.placeholder_empty)
                            },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BreakdownLine(
                            label = stringResource(R.string.label_absent_deduction),
                            value = "${SalaryCalculator.formatMoney(calc.absentDeductionPerDay)} / day",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BreakdownLine(
                            label = stringResource(R.string.label_weekly_holiday),
                            value = detail.weeklyHoliday.fullName,
                        )
                    }
                }

                // Weekly shifts summary
                item(key = "weeks_summary") {
                    DetailSectionCard(title = stringResource(R.string.detail_weeks_title)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            detail.weekShifts.forEach { ws ->
                                WeekShiftSummaryRow(ws)
                            }
                        }
                    }
                }

                // Absent days chips (if any)
                if (calc.absentDates.isNotEmpty()) {
                    item(key = "absent_days") {
                        DetailSectionCard(
                            title = stringResource(R.string.detail_absent_days_list, calc.absentDays),
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                calc.absentDates.forEach { date ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                    ) {
                                        Text(
                                            text = date.shortRowLabel,
                                            style = MaterialTheme.typography.labelLarge.merge(TabularNumberStyle),
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Recorded Daily Entries header
                item(key = "entries_header") {
                    Text(
                        text = stringResource(R.string.detail_daily_breakdown),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                    )
                }

                if (detail.recordedDays.isEmpty()) {
                    item(key = "entries_empty") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(R.string.detail_no_entries),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                } else {
                    items(
                        items = detail.recordedDays,
                        key = { "detail_day_${it.date.isoString}" },
                    ) { row ->
                        RecordedDayDetailRow(row)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun BreakdownLine(
    label: String,
    value: String,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = labelColor,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.merge(TabularNumberStyle).copy(
                fontWeight = FontWeight.SemiBold,
            ),
            color = valueColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun WeekShiftSummaryRow(ws: WeekShiftSummary) {
    val ext = ShiftPayThemeDefaults.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Week ${ws.weekIndex} · ${ws.rangeLabel}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${ws.presentCount} present · ${SalaryCalculator.formatHours(ws.overtimeHours)}h OT",
                style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        val (bg, fg, label, icon) = when (ws.shift) {
            ShiftType.DAY -> ShiftBadgeStyle(ext.dayShiftBg, ext.dayShiftFg, stringResource(R.string.shift_day), Icons.Rounded.WbSunny)
            ShiftType.NIGHT -> ShiftBadgeStyle(ext.nightShiftBg, ext.nightShiftFg, stringResource(R.string.shift_night), Icons.Rounded.NightsStay)
            ShiftType.NONE -> ShiftBadgeStyle(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, stringResource(R.string.shift_none), null)
        }
        Surface(shape = RoundedCornerShape(10.dp), color = bg) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = fg,
                )
            }
        }
    }
}

private data class ShiftBadgeStyle(
    val bg: Color,
    val fg: Color,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector?,
)

@Composable
private fun RecordedDayDetailRow(row: DayRowUi) {
    val ext = ShiftPayThemeDefaults.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (row.isPresent) ext.presentAccent else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.date.shortRowLabel,
                    style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle).copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (row.note.isNotBlank()) {
                    Text(
                        text = row.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (row.overtimeValue > 0.0) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Text(
                        text = "+${SalaryCalculator.formatHours(row.overtimeValue)}h OT",
                        style = MaterialTheme.typography.labelMedium.merge(TabularNumberStyle).copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}
